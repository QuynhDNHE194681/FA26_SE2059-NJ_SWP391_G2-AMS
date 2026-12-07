package com.example.ams.controller;

import static org.junit.Assert.*;

import com.example.ams.dto.SessionUserDTO;
import com.example.ams.dto.UserProfileDTO;
import com.example.ams.entity.User;
import com.example.ams.service.AccountValidationException;
import com.example.ams.service.AuthService;
import com.example.ams.service.UserProfileService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

/** Kiểm tra dữ liệu request/session của hai trang, không kết nối database thật. */
public class AccountControllerTest {

    @Test
    public void profileRequiresLoginAndCreatesCsrfOnGet() throws Exception {
        Profiles service = new Profiles();
        Fixture fixture = new Fixture(new UserProfileController(service), "/profile");
        fixture.hasSession = false;
        fixture.get();
        assertEquals("/ams/auth/login", fixture.redirect);
        assertFalse(fixture.hasSession);
        fixture = new Fixture(new UserProfileController(service), "/profile");
        fixture.get();
        assertEquals("/WEB-INF/views/profile.jsp", fixture.forward);
        assertTrue(fixture.attributes.get("profile") instanceof UserProfileDTO);
        assertEquals("token", fixture.attributes.get("csrfToken"));
    }

    @Test
    public void profileIgnoresInjectedIdentityFieldsAndKeepsSafeSessionType() throws Exception {
        Profiles service = new Profiles();
        Fixture fixture = new Fixture(new UserProfileController(service), "/profile");
        fixture.parameters.put("action", "update_profile");
        fixture.parameters.put("fullName", "New Name");
        fixture.parameters.put("userId", "999");
        fixture.parameters.put("email", "attacker@gmail.com");
        fixture.parameters.put("username", "attacker");
        fixture.parameters.put("role", "ADMIN");
        fixture.post();
        assertEquals(7, service.updatedId);
        assertEquals("/ams/profile", fixture.redirect);
        SessionUserDTO safe = (SessionUserDTO) fixture.sessionValues.get("user");
        assertEquals("New Name", safe.getFullName());
        assertEquals("EXPERT", safe.getRole());
        assertEquals("expert1@gmail.com", safe.getEmail());
        assertEquals("expert1", safe.getUsername());
    }

    @Test
    public void invalidCsrfNeverCallsProfileUpdate() throws Exception {
        Profiles service = new Profiles();
        Fixture fixture = new Fixture(new UserProfileController(service), "/profile");
        fixture.parameters.put("csrfToken", "forged");
        fixture.parameters.put("action", "update_profile");
        fixture.post();
        assertEquals(403, fixture.errorCode);
        assertEquals(0, service.updatedId);
    }

    @Test
    public void profileErrorsStayBesideNameAndDoNotExposeSqlDetails() throws Exception {
        Profiles service = new Profiles();
        Fixture fixture = new Fixture(new UserProfileController(service), "/profile");
        fixture.parameters.put("action", "update_profile");
        fixture.parameters.put("fullName", "");
        service.invalidName = true;
        fixture.post();
        assertEquals("Tên không hợp lệ", fixture.attributes.get("fullNameError"));
        assertEquals(true, fixture.attributes.get("editingProfile"));
        service.invalidName = false;
        service.sqlFailure = true;
        fixture.post();
        assertFalse(fixture.attributes.get("error").toString().contains("secret SQL"));
    }

    @Test
    public void passwordGetRequiresLoginAndPostRequiresCsrf() throws Exception {
        Passwords service = new Passwords();
        Fixture fixture = new Fixture(new AuthController(service), "/auth/change");
        fixture.hasSession = false;
        fixture.get();
        assertEquals("/ams/auth/login", fixture.redirect);
        fixture = new Fixture(new AuthController(service), "/auth/change");
        fixture.parameters.put("csrfToken", "forged");
        fixture.post();
        assertEquals(403, fixture.errorCode);
        assertEquals(0, service.calls);
    }

    @Test
    public void passwordUsesSessionIdentityAndEndsTheHttpSessionOnlyOnSuccess() throws Exception {
        Passwords service = new Passwords();
        Fixture fixture = new Fixture(new AuthController(service), "/auth/change");
        fixture.parameters.put("userId", "999");
        fixture.parameters.put("currentPassword", "Expert@123");
        fixture.parameters.put("newPassword", "NewPass7");
        fixture.parameters.put("confirmPassword", "NewPass7");
        fixture.post();
        assertEquals(7, service.userId);
        assertFalse(fixture.hasSession);
        assertEquals("/ams/auth/login?changed=success", fixture.redirect);
    }

    @Test
    public void passwordValidationReturnsOnlyTheErrorNeverEnteredPasswords() throws Exception {
        Passwords service = new Passwords();
        service.reject = true;
        Fixture fixture = new Fixture(new AuthController(service), "/auth/change");
        fixture.parameters.put("currentPassword", "SecretCurrent1");
        fixture.parameters.put("newPassword", "SecretNext2");
        fixture.parameters.put("confirmPassword", "SecretNext2");
        fixture.post();
        assertEquals("/WEB-INF/views/auth/change-password.jsp", fixture.forward);
        assertEquals("Sai mật khẩu", fixture.attributes.get("currentPasswordError"));
        assertTrue(fixture.hasSession);
        assertFalse(fixture.attributes.values().toString().contains("Secret"));
        assertFalse(fixture.sessionValues.values().toString().contains("Secret"));
    }

    @Test
    public void successScreenIsAvailableAfterSessionInvalidation() throws Exception {
        Fixture fixture = new Fixture(new AuthController(new Passwords()), "/auth/login");
        fixture.hasSession = false;
        fixture.parameters.put("changed", "success");
        fixture.get();
        assertEquals("/WEB-INF/views/auth/change-password-success.jsp", fixture.forward);
    }

    private static class Profiles extends UserProfileService {

        private final User user = new User();
        private int updatedId;
        private boolean invalidName;
        private boolean sqlFailure;

        Profiles() {
            user.setId(7);
            user.setUsername("expert1");
            user.setEmail("expert1@gmail.com");
            user.setFullName("Original");
            user.setRole("EXPERT");
            user.setStatus("ACTIVE");
        }

        @Override
        public UserProfileDTO getProfile(int id) {
            return new UserProfileDTO(user);
        }

        @Override
        public UserProfileDTO updateFullName(int id, String name) throws SQLException {
            if (invalidName) {
                throw new AccountValidationException("fullName", "Tên không hợp lệ");
            }
            if (sqlFailure) {
                throw new SQLException("secret SQL details");
            }
            updatedId = id;
            user.setFullName(name);
            return new UserProfileDTO(user);
        }
    }

    private static class Passwords extends AuthService {

        private int calls;
        private int userId;
        private boolean reject;

        @Override
        public void changePassword(int id, String current, String next, String confirm) {
            calls++;
            userId = id;
            if (reject) {
                throw new AccountValidationException("currentPassword", "Sai mật khẩu");
            }
        }
    }

    private static class Fixture {

        private final HttpServlet controller;
        private final String path;
        private final Map<String, Object> sessionValues = new HashMap<>();
        private final Map<String, Object> attributes = new HashMap<>();
        private final Map<String, String> parameters = new HashMap<>();
        private boolean hasSession = true;
        private String redirect;
        private String forward;
        private int errorCode;
        private final HttpServletRequest request;
        private final HttpServletResponse response;

        Fixture(HttpServlet controller, String path) throws Exception {
            this.controller = controller;
            this.path = path;
            sessionValues.put("userId", 7);
            sessionValues.put("userRole", "EXPERT");
            sessionValues.put("csrfToken", "token");
            parameters.put("csrfToken", "token");
            ServletContext context = (ServletContext) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { ServletContext.class },
                (proxy, method, args) -> null
            );
            controller.init(
                new ServletConfig() {
                    public String getServletName() {
                        return "account-test";
                    }

                    public ServletContext getServletContext() {
                        return context;
                    }

                    public String getInitParameter(String name) {
                        return null;
                    }

                    public Enumeration<String> getInitParameterNames() {
                        return Collections.emptyEnumeration();
                    }
                }
            );
            HttpSession session = (HttpSession) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpSession.class },
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getAttribute":
                            return sessionValues.get(args[0]);
                        case "setAttribute":
                            sessionValues.put((String) args[0], args[1]);
                            return null;
                        case "removeAttribute":
                            sessionValues.remove(args[0]);
                            return null;
                        case "invalidate":
                            hasSession = false;
                            sessionValues.clear();
                            return null;
                        default:
                            return null;
                    }
                }
            );
            request = (HttpServletRequest) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpServletRequest.class },
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getServletPath":
                            return this.path;
                        case "getContextPath":
                            return "/ams";
                        case "getParameter":
                            return parameters.get(args[0]);
                        case "getAttribute":
                            return attributes.get(args[0]);
                        case "setAttribute":
                            attributes.put((String) args[0], args[1]);
                            return null;
                        case "getSession":
                            if (!hasSession && (args == null || args.length == 0 || Boolean.TRUE.equals(args[0]))) {
                                hasSession = true;
                            }
                            if (hasSession) {
                                return session;
                            }
                            return null;
                        case "getRequestDispatcher":
                            String target = (String) args[0];
                            return Proxy.newProxyInstance(
                                getClass().getClassLoader(),
                                new Class[] { RequestDispatcher.class },
                                (p, m, a) -> {
                                    if (m.getName().equals("forward")) {
                                        forward = target;
                                    }
                                    return null;
                                }
                            );
                        default:
                            return null;
                    }
                }
            );
            response = (HttpServletResponse) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpServletResponse.class },
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "sendRedirect":
                            redirect = (String) args[0];
                            break;
                        case "sendError":
                            errorCode = (Integer) args[0];
                            break;
                        default:
                            break;
                    }
                    return null;
                }
            );
        }

        void get() throws Exception {
            if (controller instanceof UserProfileController profile) {
                profile.doGet(request, response);
            } else {
                ((AuthController) controller).doGet(request, response);
            }
        }

        void post() throws Exception {
            if (controller instanceof UserProfileController profile) {
                profile.doPost(request, response);
            } else {
                ((AuthController) controller).doPost(request, response);
            }
        }
    }
}
