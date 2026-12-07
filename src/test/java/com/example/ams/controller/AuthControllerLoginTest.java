/**
 * Kiểm thử xử lý HTTP của chức năng đăng nhập mà không cần servlet container hay cơ sở dữ liệu.
 * <p>
 * Tổng quan: các hàm test kiểm tra phiên ACTIVE, tài khoản PENDING/LOCKED/INACTIVE và CSRF;
 * Fixture dựng yêu cầu giả, cấp kết quả dịch vụ và ghi nhận chuyển trang.
 */
package com.example.ams.controller;

import static org.junit.Assert.*;

import com.example.ams.dao.AuditLogDAO;
import com.example.ams.dto.LoginRequestDTO;
import com.example.ams.dto.SessionDTO;
import com.example.ams.dto.SessionUserDTO;
import com.example.ams.entity.AuditLog;
import com.example.ams.entity.User;
import com.example.ams.service.AuthService;
import com.example.ams.util.PasswordResetRateLimiter;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;

// Kiểm tra CSRF, tài khoản chờ, việc đổi ID phiên và lỗi biểu mẫu.

public class AuthControllerLoginTest {

    @Test
    public void googleStartRequiresCsrfForPostAndRedirectsToGoogle() throws Exception {
        Fixture fixture = new Fixture(AuthService.LoginStatus.ACTIVE);
        fixture.servletPath = "/auth/google";
        fixture.parameters.put("csrfToken", "wrong");
        fixture.submit();
        assertEquals(403, fixture.errorCode.get());
        assertNull(fixture.sessionValues.get("googleLoginState"));
        fixture.parameters.put("csrfToken", "valid-csrf");
        fixture.submit();
        assertTrue(fixture.redirect.get().startsWith("https://accounts.google.com/"));
        assertNotNull(fixture.sessionValues.get("googleLoginNonce"));
        assertNotNull(fixture.sessionValues.get("googleLoginVerifier"));
        assertNull(fixture.sessionValues.get("sessionToken"));
    }

    @Test
    public void googleCallbackAuthenticatesAndCannotBeReplayed() throws Exception {
        Fixture fixture = new Fixture(AuthService.LoginStatus.ACTIVE);
        fixture.servletPath = "/auth/google";
        fixture.controller.doGet(fixture.request, fixture.response);
        fixture.parameters.put("state", (String) fixture.sessionValues.get("googleLoginState"));
        fixture.parameters.put("code", "valid-google-code");
        fixture.servletPath = "/auth/google/callback";
        fixture.controller.doGet(fixture.request, fixture.response);
        assertEquals(1, fixture.googleCalls.get());
        assertEquals(1, fixture.rotations.get());
        assertEquals("auth-token", fixture.sessionValues.get("sessionToken"));
        assertEquals("/ams/dashboard", fixture.redirect.get());
        assertNull(fixture.sessionValues.get("googleLoginState"));
        assertNull(fixture.sessionValues.get("googleLoginNonce"));
        assertNull(fixture.sessionValues.get("googleLoginVerifier"));
        fixture.controller.doGet(fixture.request, fixture.response);
        assertEquals(1, fixture.googleCalls.get());
        assertNotNull(fixture.requestValues.get("error"));
    }

    @Test
    public void googleCallbackHonoursNonActiveAccountStatus() throws Exception {
        for (AuthService.LoginStatus status : new AuthService.LoginStatus[] {
            AuthService.LoginStatus.PENDING,
            AuthService.LoginStatus.LOCKED,
            AuthService.LoginStatus.INACTIVE,
        }) {
            Fixture fixture = new Fixture(status);
            fixture.servletPath = "/auth/google";
            fixture.controller.doGet(fixture.request, fixture.response);
            fixture.parameters.put("state", (String) fixture.sessionValues.get("googleLoginState"));
            fixture.parameters.put("code", "valid-google-code");
            fixture.servletPath = "/auth/google/callback";
            fixture.controller.doGet(fixture.request, fixture.response);
            assertEquals(1, fixture.googleCalls.get());
            assertNull(fixture.sessionValues.get("sessionToken"));
            if (status == AuthService.LoginStatus.PENDING) {
                assertEquals("/ams/auth/pending", fixture.redirect.get());
            } else {
                assertEquals("/WEB-INF/views/auth/login.jsp", fixture.forward.get());
                assertNotNull(fixture.requestValues.get("error"));
            }
        }
    }

    @Test
    public void invalidGoogleCallbacksNeverInvokeAuthentication() throws Exception {
        for (String mode : new String[] { "expired", "cancelled", "missing-code", "wrong-state" }) {
            Fixture fixture = new Fixture(AuthService.LoginStatus.ACTIVE);
            fixture.servletPath = "/auth/google";
            fixture.controller.doGet(fixture.request, fixture.response);
            fixture.parameters.put("state", (String) fixture.sessionValues.get("googleLoginState"));
            if ("expired".equals(mode)) fixture.sessionValues.put("googleLoginStateExpires", 0L);
            if ("cancelled".equals(mode)) fixture.parameters.put("error", "access_denied");
            if ("wrong-state".equals(mode)) fixture.parameters.put("state", "wrong");
            fixture.servletPath = "/auth/google/callback";
            fixture.controller.doGet(fixture.request, fixture.response);
            assertNotNull(fixture.requestValues.get("error"));
            assertEquals("/WEB-INF/views/auth/google-login.jsp", fixture.forward.get());
            assertNull(fixture.sessionValues.get("sessionToken"));
            assertEquals(0, fixture.googleCalls.get());
        }
    }

    //** Keep the session active until logout is confirmed with a valid CSRF token. *//
    @Test
    public void logoutRequiresConfirmation() throws Exception {
        Fixture fixture = new Fixture(AuthService.LoginStatus.ACTIVE);
        fixture.servletPath = "/auth/logout";
        fixture.sessionValues.put("sessionToken", "auth-token");

        fixture.submit();
        assertEquals("/ams/auth/logout", fixture.redirect.get());
        assertEquals(0, fixture.logoutCalls.get());
        assertEquals(0, fixture.invalidations.get());

        fixture.controller.doGet(fixture.request, fixture.response);
        assertEquals("/WEB-INF/views/auth/logout.jsp", fixture.forward.get());

        fixture.parameters.put("confirmLogout", "yes");
        fixture.parameters.put("csrfToken", "forged");
        fixture.submit();
        assertEquals(403, fixture.errorCode.get());
        assertEquals(0, fixture.logoutCalls.get());

        fixture.parameters.put("csrfToken", "valid-csrf");
        fixture.submit();
        assertEquals(1, fixture.logoutCalls.get());
        assertEquals(1, fixture.invalidations.get());
        assertEquals("/ams/auth/login", fixture.redirect.get());
    }

    // HuyLQ UPDATE Phan quyen
    //** Redirect each authenticated role without trusting a role submitted by the browser. *//
    @Test
    public void activeLoginRedirectsByAccountRole() throws Exception {
        Map<String, String> destinations = Map.of(
            "ADMIN",
            "/admin/dashboard",
            "TEACHER",
            "/dashboard",
            "STUDENT",
            "/dashboard",
            "EXPERT",
            "/classes"
        );
        //HuyLQ thêm. Không sửa
        // Expert có dashboard riêng; các vai trò khác vẫn được kiểm tra theo luồng hiện tại.
        destinations = new HashMap<>(destinations);
        destinations.put("EXPERT", "/expert/dashboard");
        //Hết phần HuyLQ
        for (var entry : destinations.entrySet()) {
            Fixture fixture = new Fixture(AuthService.LoginStatus.ACTIVE, entry.getKey());
            fixture.parameters.put("role", "ADMIN");
            fixture.submit();
            assertEquals("/ams" + entry.getValue(), fixture.redirect.get());
            assertEquals(entry.getKey(), fixture.sessionValues.get("userRole"));
        }
    }

    // Tài khoản ACTIVE được đổi ID phiên và lưu thông tin người dùng an toàn.

    @Test
    public void activeLoginRotatesSessionAndClearsTemporaryState() throws Exception {
        Fixture fixture = new Fixture(AuthService.LoginStatus.ACTIVE);
        fixture.sessionValues.put("captcha", "ABC123");
        fixture.sessionValues.put("resetCode", "999999");
        fixture.sessionValues.put("pendingUserId", 7);
        fixture.submit();
        assertEquals(1, fixture.rotations.get());
        assertEquals("/ams/dashboard", fixture.redirect.get());
        assertEquals("auth-token", fixture.sessionValues.get("sessionToken"));
        assertEquals(1, fixture.auditCalls.get());
        assertEquals(7, fixture.sessionValues.get("userId"));
        assertTrue(fixture.sessionValues.get("user") instanceof SessionUserDTO);
        assertNull(fixture.sessionValues.get("captcha"));
        assertNull(fixture.sessionValues.get("resetCode"));
        assertNull(fixture.sessionValues.get("pendingUserId"));
    }

    // Tài khoản PENDING chỉ nhận dữ liệu xác minh, không nhận token đăng nhập.

    @Test
    public void pendingLoginNeverCreatesAuthenticatedSession() throws Exception {
        Fixture fixture = new Fixture(AuthService.LoginStatus.PENDING);
        fixture.submit();
        assertEquals("/ams/auth/pending", fixture.redirect.get());
        assertEquals(7, fixture.sessionValues.get("pendingUserId"));
        assertNull(fixture.sessionValues.get("sessionToken"));
        assertEquals(0, fixture.rotations.get());
    }

    // Tài khoản bị khóa hoặc ngừng hoạt động hiển thị lỗi tương ứng.

    @Test
    public void blockedStatusesStayOnLoginForm() throws Exception {
        for (AuthService.LoginStatus status : new AuthService.LoginStatus[] {
            AuthService.LoginStatus.LOCKED,
            AuthService.LoginStatus.INACTIVE,
        }) {
            Fixture fixture = new Fixture(status);
            fixture.submit();
            assertEquals("/WEB-INF/views/auth/login.jsp", fixture.forward.get());
            assertNull(fixture.sessionValues.get("sessionToken"));
            assertEquals("Student1", fixture.requestValues.get("username"));
            assertTrue(
                ((String) fixture.requestValues.get("error")).contains(
                    status == AuthService.LoginStatus.LOCKED ? "locked" : "inactive"
                )
            );
        }
    }

    // Biểu mẫu có CSRF giả bị từ chối trước khi gọi dịch vụ đăng nhập.

    @Test
    public void invalidCsrfIsRejected() throws Exception {
        Fixture fixture = new Fixture(AuthService.LoginStatus.ACTIVE);
        fixture.parameters.put("csrfToken", "forged");
        fixture.submit();
        assertEquals(403, fixture.errorCode.get());
        assertEquals(0, fixture.loginCalls.get());
        assertNull(fixture.redirect.get());
    }

    // Dựng các đối tượng servlet tối thiểu để gọi trực tiếp controller.

    private static final class Fixture {

        private final Map<String, Object> sessionValues = new HashMap<>();
        private final Map<String, Object> requestValues = new HashMap<>();
        private final Map<String, String> parameters = new HashMap<>();
        private final AtomicInteger rotations = new AtomicInteger();
        private final AtomicInteger loginCalls = new AtomicInteger();
        private final AtomicInteger googleCalls = new AtomicInteger();
        private final AtomicInteger auditCalls = new AtomicInteger();
        private final AtomicInteger logoutCalls = new AtomicInteger();
        private final AtomicInteger invalidations = new AtomicInteger();
        private final AtomicInteger errorCode = new AtomicInteger();
        private final AtomicReference<String> redirect = new AtomicReference<>();
        private final AtomicReference<String> forward = new AtomicReference<>();
        private final AuthController controller;
        private String servletPath = "/auth/login";
        private final HttpSession session;
        private final HttpServletRequest request;
        private final HttpServletResponse response;

        // Cấp kết quả xác thực mong muốn cho mỗi tình huống kiểm thử.

        private Fixture(AuthService.LoginStatus status) {
            this(status, "STUDENT");
        }

        // HuyLQ UPDATE Phan quyen
        //** Supply the account role returned by the login service. *//
        private Fixture(AuthService.LoginStatus status, String role) {
            parameters.put("username", "Student1");
            parameters.put("password", "Password1");
            parameters.put("csrfToken", "valid-csrf");
            sessionValues.put("csrfToken", "valid-csrf");
            User account = new User();
            account.setId(7);
            account.setUsername("Student1");
            account.setEmail("student1@gmail.com");
            account.setRole(role);
            SessionUserDTO safeUser = new SessionUserDTO(account);
            SessionDTO token = new SessionDTO(
                "auth-token",
                7,
                LocalDateTime.now(),
                LocalDateTime.now().plusMinutes(30),
                "ACTIVE"
            );
            AuthService service = new AuthService() {
                // Trả về kết quả dịch vụ xác thực đã định trước.
                @Override
                public LoginResult login(LoginRequestDTO input) {
                    loginCalls.incrementAndGet();
                    return new LoginResult(
                        status,
                        status == LoginStatus.ACTIVE ? token : null,
                        status == LoginStatus.ACTIVE || status == LoginStatus.PENDING ? safeUser : null
                    );
                }

                @Override
                public LoginResult loginWithGoogle(com.example.ams.dto.GoogleAccountDTO profile) {
                    googleCalls.incrementAndGet();
                    assertEquals("student1@gmail.com", profile.email());
                    SessionDTO resultSession = null;
                    SessionUserDTO resultUser = null;
                    if (status == LoginStatus.ACTIVE) resultSession = token;
                    if (status == LoginStatus.ACTIVE || status == LoginStatus.PENDING) resultUser = safeUser;
                    return new LoginResult(status, resultSession, resultUser);
                }

                // Tránh tác động đến bộ quản lý phiên thật.
                @Override
                public void logout(String value) {
                    logoutCalls.incrementAndGet();
                }
            };
            AuditLogDAO auditLogDAO = new AuditLogDAO() {
                // Ghi nhận lệnh lưu lịch sử mà không ghi dữ liệu thử vào database thật.
                @Override
                public int save(AuditLog log) {
                    auditCalls.incrementAndGet();
                    assertEquals(Integer.valueOf(7), log.getUserId());
                    assertEquals("User signed in", log.getAction());
                    return 1;
                }
            };
            com.example.ams.util.GoogleOAuthUtil google = new com.example.ams.util.GoogleOAuthUtil(
                "client-id",
                "client-secret",
                "http://localhost:8080/ams/auth/google/callback"
            ) {
                @Override
                public com.example.ams.dto.GoogleAccountDTO authenticate(String code, String verifier, String nonce) {
                    assertNotNull(verifier);
                    assertNotNull(nonce);
                    return new com.example.ams.dto.GoogleAccountDTO(
                        "google-subject",
                        "student1@gmail.com",
                        "Student",
                        true,
                        ""
                    );
                }
            };
            controller = new AuthController(service, new PasswordResetRateLimiter(), auditLogDAO, google);
            session = (HttpSession) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpSession.class },
                (proxy, method, args) ->
                    switch (method.getName()) {
                        case "getAttribute" -> sessionValues.get(args[0]);
                        case "setAttribute" -> {
                            sessionValues.put((String) args[0], args[1]);
                            yield null;
                        }
                        case "removeAttribute" -> {
                            sessionValues.remove(args[0]);
                            yield null;
                        }
                        case "setMaxInactiveInterval" -> null;
                        case "invalidate" -> {
                            invalidations.incrementAndGet();
                            yield null;
                        }
                        default -> null;
                    }
            );
            request = (HttpServletRequest) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpServletRequest.class },
                (proxy, method, args) ->
                    switch (method.getName()) {
                        case "getServletPath" -> servletPath;
                        case "getContextPath" -> "/ams";
                        case "getSession" -> session;
                        case "getParameter" -> parameters.get(args[0]);
                        case "setAttribute" -> {
                            requestValues.put((String) args[0], args[1]);
                            yield null;
                        }
                        case "changeSessionId" -> {
                            rotations.incrementAndGet();
                            yield "new-session-id";
                        }
                        case "getRequestDispatcher" -> dispatcher((String) args[0]);
                        default -> null;
                    }
            );
            response = (HttpServletResponse) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpServletResponse.class },
                (proxy, method, args) -> {
                    if ("sendRedirect".equals(method.getName())) redirect.set((String) args[0]);
                    if ("sendError".equals(method.getName())) errorCode.set((Integer) args[0]);
                    return null;
                }
            );
        }

        // Ghi nhận trang mà controller chọn để chuyển tiếp.

        private RequestDispatcher dispatcher(String path) {
            return (RequestDispatcher) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { RequestDispatcher.class },
                (proxy, method, args) -> {
                    if ("forward".equals(method.getName())) forward.set(path);
                    return null;
                }
            );
        }

        // Gửi một yêu cầu POST qua phương thức thật của controller.

        private void submit() throws Exception {
            controller.doPost(request, response);
        }
    }
}
