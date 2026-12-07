package com.example.ams.controller;

import static org.junit.Assert.*;

import com.example.ams.service.AuthService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;

public class AuthControllerResetTest {

    @Test
    public void limitsEmailRequestsWithoutCallingServiceAgain() throws Exception {
        Fixture fixture = new Fixture("/auth/forgot");
        fixture.parameters.put("usernameOrEmail", "student@gmail.com");

        for (int i = 0; i < 11; i++) fixture.submit();

        assertEquals(10, fixture.forgotCalls.get());
        assertEquals("/WEB-INF/views/auth/forgot.jsp", fixture.forward.get());
        assertEquals("student@gmail.com", fixture.sessionValues.get("resetIdentifier"));
        assertEquals("Too many reset requests. Please try again in 10 minutes.", fixture.requestValues.get("error"));
    }

    @Test
    public void unregisteredUsernameStaysOnFormWithFieldError() throws Exception {
        Fixture fixture = new Fixture("/auth/forgot");
        fixture.missingAccount = true;
        fixture.parameters.put("usernameOrEmail", "notRegistered");

        fixture.submit();

        assertEquals(1, fixture.forgotCalls.get());
        assertEquals("/WEB-INF/views/auth/forgot.jsp", fixture.forward.get());
        assertEquals("Username or email address is not registered.", fixture.requestValues.get("fieldError"));
        assertEquals("notRegistered", fixture.requestValues.get("usernameOrEmail"));
        assertNull(fixture.sessionValues.get("resetIdentifier"));
    }

    @Test
    public void dailyLimitStaysOnForgotFormAndPreservesIdentifier() throws Exception {
        Fixture fixture = new Fixture("/auth/forgot");
        fixture.dailyLimitReached = true;
        fixture.parameters.put("usernameOrEmail", "student@gmail.com");

        fixture.submit();

        assertEquals("/WEB-INF/views/auth/forgot.jsp", fixture.forward.get());
        assertEquals(
            "You can request a password reset code only twice within 24 hours. Please try again later.",
            fixture.requestValues.get("fieldError")
        );
        assertEquals("student@gmail.com", fixture.requestValues.get("usernameOrEmail"));
        assertNull(fixture.sessionValues.get("resetIdentifier"));
    }

    @Test
    public void limitsCodeGuessesAndRejectsMissingCsrf() throws Exception {
        Fixture fixture = new Fixture("/auth/verify-reset");
        fixture.parameters.put("code", "123456");
        fixture.parameters.put("csrfToken", "wrong");
        fixture.submit();
        assertEquals(403, fixture.errorCode.get());
        assertEquals(0, fixture.verifyCalls.get());

        fixture.parameters.put("csrfToken", "valid-csrf");
        for (int i = 0; i < 11; i++) fixture.submit();
        assertEquals(10, fixture.verifyCalls.get());
        assertEquals("Too many code attempts. Please try again in 10 minutes.", fixture.requestValues.get("error"));
    }

    private static final class Fixture {

        private final Map<String, Object> sessionValues = new HashMap<>();
        private final Map<String, Object> requestValues = new HashMap<>();
        private final Map<String, String> parameters = new HashMap<>();
        private final AtomicInteger forgotCalls = new AtomicInteger();
        private final AtomicInteger verifyCalls = new AtomicInteger();
        private final AtomicInteger errorCode = new AtomicInteger();
        private final AtomicReference<String> forward = new AtomicReference<>();
        private final AuthController controller;
        private final HttpServletRequest request;
        private final HttpServletResponse response;
        private boolean missingAccount;
        private boolean dailyLimitReached;

        private Fixture(String path) {
            parameters.put("csrfToken", "valid-csrf");
            sessionValues.put("csrfToken", "valid-csrf");
            AuthService service = new AuthService() {
                @Override
                public void forgotPassword(String identifier) {
                    forgotCalls.incrementAndGet();
                    if (missingAccount) throw new IllegalArgumentException(
                        "Username or email address is not registered."
                    );
                    if (dailyLimitReached) {
                        throw new IllegalArgumentException(
                            "You can request a password reset code only twice within 24 hours. Please try again later."
                        );
                    }
                }

                @Override
                public boolean verifyResetCode(String code) {
                    verifyCalls.incrementAndGet();
                    return false;
                }
            };
            controller = new AuthController(service);
            HttpSession session = (HttpSession) Proxy.newProxyInstance(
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
                        default -> null;
                    }
            );
            request = (HttpServletRequest) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpServletRequest.class },
                (proxy, method, args) ->
                    switch (method.getName()) {
                        case "getServletPath" -> path;
                        case "getRemoteAddr" -> "192.0.2.1";
                        case "getSession" -> session;
                        case "getParameter" -> parameters.get(args[0]);
                        case "setAttribute" -> {
                            requestValues.put((String) args[0], args[1]);
                            yield null;
                        }
                        case "getRequestDispatcher" -> dispatcher((String) args[0]);
                        default -> null;
                    }
            );
            response = (HttpServletResponse) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { HttpServletResponse.class },
                (proxy, method, args) -> {
                    if ("sendError".equals(method.getName())) errorCode.set((Integer) args[0]);
                    return null;
                }
            );
        }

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

        private void submit() throws Exception {
            controller.doPost(request, response);
        }
    }
}
