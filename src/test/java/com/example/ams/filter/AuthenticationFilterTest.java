/**
 * Kiểm thử đường dẫn bảo vệ dựa trên phiên và trạng thái tài khoản.
 *
 * Tổng quan: các hàm test kiểm tra khách, tài khoản đang chờ, ACTIVE và bị khóa;
 * Fixture dựng yêu cầu và kết quả tra cứu giả để kiểm tra bộ lọc.
 */
package com.example.ams.filter;

import static org.junit.Assert.*;

import com.example.ams.dao.UserDAO;
import com.example.ams.dto.SessionDTO;
import com.example.ams.dto.SessionUserDTO;
import com.example.ams.entity.User;
import com.example.ams.service.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;

// Kiểm tra quyền truy cập của khách và các trạng thái tài khoản.

public class AuthenticationFilterTest {

    // Dữ liệu chờ xác minh không cấp quyền truy cập dashboard.

    @Test
    public void pendingContextIsNotAuthenticated() throws Exception {
        Fixture fixture = new Fixture(null);
        fixture.attributes.put("pendingUserId", 7);
        fixture.filter.doFilter(fixture.request("/ams/dashboard"), fixture.response, fixture.chain);
        assertFalse(fixture.called.get());
        assertEquals("/ams/auth/login", fixture.redirect.get());
    }

    // Tài khoản ACTIVE trong cơ sở dữ liệu được truy cập dashboard.

    @Test
    public void activeAccountGetsSafeSessionUser() throws Exception {
        Fixture fixture = new Fixture("ACTIVE");
        fixture.attributes.put("sessionToken", "test-token");
        fixture.filter.doFilter(fixture.request("/ams/dashboard"), fixture.response, fixture.chain);
        assertTrue(fixture.called.get());
        assertNull(fixture.redirect.get());
        assertTrue(fixture.attributes.get("user") instanceof SessionUserDTO);
        assertEquals("STUDENT", fixture.attributes.get("userRole"));
    }

    // Trạng thái tài khoản thay đổi làm phiên đăng nhập cũ mất hiệu lực.

    @Test
    public void lockedAccountLosesOldSession() throws Exception {
        Fixture fixture = new Fixture("LOCKED");
        fixture.attributes.put("sessionToken", "test-token");
        fixture.filter.doFilter(fixture.request("/ams/dashboard"), fixture.response, fixture.chain);
        assertFalse(fixture.called.get());
        assertTrue(fixture.invalidated.get());
        assertEquals("/ams/auth/login", fixture.redirect.get());
    }

    // Đường dẫn đăng ký công khai vẫn truy cập được khi chưa đăng nhập.

    @Test
    public void registerRouteStaysPublic() throws Exception {
        Fixture fixture = new Fixture(null);
        fixture.filter.doFilter(fixture.request("/ams/auth/register"), fixture.response, fixture.chain);
        assertTrue(fixture.called.get());
    }

    // Đã đăng nhập nhưng sai quyền phải trả 403, không chuyển tới dashboard của role khác.
    @Test
    public void studentCannotOpenRestrictedRoutes() throws Exception {
        String[] paths = {
            "/admin/settings",
            "/expert/class/create",
            "/expert/dashboard",
            "/teacher/students",
            "/groups",
            "/evaluations",
        };
        for (String path : paths) {
            Fixture fixture = new Fixture("ACTIVE");
            fixture.attributes.put("sessionToken", "test-token");
            fixture.filter.doFilter(fixture.request("/ams" + path), fixture.response, fixture.chain);
            assertEquals(path, Integer.valueOf(403), fixture.errorStatus.get());
            assertFalse(path, fixture.called.get());
            assertNull(path, fixture.redirect.get());
            assertFalse(path, fixture.invalidated.get());
        }
    }

    @Test
    public void expertCannotOpenStudentRoutes() throws Exception {
        String[] paths = { "/student/dashboard", "/tasks", "/scopes" };
        for (String path : paths) {
            Fixture fixture = new Fixture("ACTIVE", "EXPERT");
            fixture.attributes.put("sessionToken", "test-token");
            fixture.filter.doFilter(fixture.request("/ams" + path), fixture.response, fixture.chain);
            assertEquals(path, Integer.valueOf(403), fixture.errorStatus.get());
            assertFalse(path, fixture.called.get());
            assertNull(path, fixture.redirect.get());
        }
    }

    @Test
    public void expertCanOpenOwnDashboard() throws Exception {
        Fixture fixture = new Fixture("ACTIVE", "EXPERT");
        fixture.attributes.put("sessionToken", "test-token");
        fixture.filter.doFilter(fixture.request("/ams/expert/dashboard"), fixture.response, fixture.chain);
        assertTrue(fixture.called.get());
        assertNull(fixture.errorStatus.get());
    }

    // Giữ các đối tượng yêu cầu cần thiết cho kiểm thử bộ lọc.

    private static final class Fixture {

        private final Map<String, Object> attributes = new HashMap<>();
        private final AtomicBoolean called = new AtomicBoolean();
        private final AtomicBoolean invalidated = new AtomicBoolean();
        private final AtomicReference<String> redirect = new AtomicReference<>();
        private final AtomicReference<Integer> errorStatus = new AtomicReference<>();
        private final AuthenticationFilter filter;
        private final HttpSession session;
        private final HttpServletResponse response;
        private final FilterChain chain = (request, response) -> called.set(true);

        // Cấp kết quả tra cứu phiên và tài khoản giả mà không dùng cơ sở dữ liệu.

        private Fixture(String status) {
            this(status, "STUDENT");
        }

        private Fixture(String status, String role) {
            SessionDTO token = new SessionDTO(
                "test-token",
                7,
                LocalDateTime.now(),
                LocalDateTime.now().plusMinutes(30),
                "ACTIVE"
            );
            AuthService authService = new AuthService() {
                // Trả về phiên có token cho trường hợp đã đăng nhập.
                @Override
                public SessionDTO getSession(String value) {
                    return "test-token".equals(value) ? token : null;
                }

                // Tránh thay đổi bộ quản lý phiên thật khi kiểm thử.
                @Override
                public void refresh(String value) {}

                // Bỏ qua tác động đăng xuất bên ngoài phạm vi kiểm thử.
                @Override
                public void logout(String value) {}
            };
            UserDAO userDAO = new UserDAO() {
                // Trả về trạng thái tài khoản giả tương ứng với tình huống kiểm thử.
                @Override
                public User findById(int id) throws SQLException {
                    User user = new User();
                    user.setId(id);
                    user.setUsername("student1");
                    user.setFullName("Student One");
                    user.setRole(role);
                    user.setStatus(status);
                    user.setPassword("secret-hash");
                    return user;
                }
            };
            filter = new AuthenticationFilter(authService, userDAO);
            session = (HttpSession) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpSession.class },
                (proxy, method, args) ->
                    switch (method.getName()) {
                        case "getAttribute" -> attributes.get(args[0]);
                        case "setAttribute" -> {
                            attributes.put((String) args[0], args[1]);
                            yield null;
                        }
                        case "removeAttribute" -> {
                            attributes.remove(args[0]);
                            yield null;
                        }
                        case "invalidate" -> {
                            invalidated.set(true);
                            yield null;
                        }
                        default -> null;
                    }
            );
            response = (HttpServletResponse) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpServletResponse.class },
                (proxy, method, args) -> {
                    if ("sendRedirect".equals(method.getName())) redirect.set((String) args[0]);
                    if ("sendError".equals(method.getName())) errorStatus.set((Integer) args[0]);
                    return null;
                }
            );
        }

        // Dựng yêu cầu HTTP cho đường dẫn cần kiểm tra.

        private HttpServletRequest request(String path) {
            return (HttpServletRequest) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpServletRequest.class },
                (proxy, method, args) ->
                    switch (method.getName()) {
                        case "getRequestURI" -> path;
                        case "getContextPath" -> "/ams";
                        case "getSession" -> session;
                        default -> null;
                    }
            );
        }
    }
}
