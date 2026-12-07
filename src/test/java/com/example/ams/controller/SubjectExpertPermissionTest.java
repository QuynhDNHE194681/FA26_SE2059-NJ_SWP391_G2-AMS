package com.example.ams.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.Test;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

/** Check the real admin and CSRF guards without touching database assignments. */
public class SubjectExpertPermissionTest {
    @Test
    public void otherRolesCannotAssignOrRevokeEvenWithValidCsrf() throws Exception {
        for (String action : new String[]{"assignSubjectExpert", "revokeSubjectExpert"}) {
            for (String role : new String[]{null, "EXPERT", "TEACHER", "STUDENT"}) {
                Fixture fixture = new Fixture(role, action);
                // Request parameters must never grant the Admin role.
                fixture.parameters.put("userRole", "ADMIN");
                new SettingsController().doPost(fixture.request, fixture.response);
                assertEquals("/ams/auth/login", fixture.redirect);
            }
        }
    }

    @Test
    public void adminCannotAssignOrRevokeWithMissingOrForgedCsrf() throws Exception {
        for (String action : new String[]{"assignSubjectExpert", "revokeSubjectExpert"}) {
            for (String token : new String[]{null, "forged"}) {
                Fixture fixture = new Fixture("ADMIN", action);
                fixture.parameters.put("csrfToken", token);
                new SettingsController().doPost(fixture.request, fixture.response);
                assertEquals(403, fixture.status);
                assertNull(fixture.redirect);
            }
        }
    }

    @Test
    public void invalidRevokeIdsReturnToSubjectWithoutCallingDatabase() throws Exception {
        Fixture fixture = new Fixture("ADMIN", "revokeSubjectExpert");
        fixture.parameters.put("expertId", "not-an-id");
        new SettingsController().doPost(fixture.request, fixture.response);
        assertEquals("/ams/admin/settings/subjects/detail?id=100&result=expert-assignment-not-found", fixture.redirect);
        fixture = new Fixture("ADMIN", "revokeSubjectExpert");
        fixture.parameters.put("subjectId", "-1");
        new SettingsController().doPost(fixture.request, fixture.response);
        assertEquals("/ams/admin/settings/subjects?result=expert-assignment-not-found", fixture.redirect);
    }

    private static class Fixture {
        final Map<String, String> parameters = new HashMap<>();
        final HttpServletRequest request;
        final HttpServletResponse response;
        int status;
        String redirect;

        Fixture(String role, String action) {
            parameters.put("action", action);
            parameters.put("subjectId", "100");
            parameters.put("expertId", "10");
            parameters.put("csrfToken", "test-token");
            HttpSession session = (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{HttpSession.class}, (p, method, args) -> {
                if (method.getName().equals("getAttribute")) {
                    if (args[0].equals("userRole")) return role;
                    if (args[0].equals("csrfToken")) return "test-token";
                }
                return null;
            });
            request = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{HttpServletRequest.class}, (p, method, args) -> {
                switch (method.getName()) {
                    case "getSession": return role == null ? null : session;
                    case "getParameter": return parameters.get(args[0]);
                    case "getContextPath": return "/ams";
                    default: return null;
                }
            });
            response = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{HttpServletResponse.class}, (p, method, args) -> {
                if (method.getName().equals("sendRedirect")) redirect = (String) args[0];
                if (method.getName().equals("sendError")) status = (Integer) args[0];
                return null;
            });
        }
    }
}
