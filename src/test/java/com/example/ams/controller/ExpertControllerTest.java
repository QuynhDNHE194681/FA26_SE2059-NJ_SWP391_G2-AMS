package com.example.ams.controller;

import static org.junit.Assert.*;

import com.example.ams.dto.*;
import com.example.ams.entity.User;
import com.example.ams.service.ExpertDashboardService;
import com.example.ams.service.ExpertTemplateService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.lang.reflect.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.Test;

public class ExpertControllerTest {

    @Test
    public void dashboardUsesAuthenticatedIdentityAndForwardsModel() throws Exception {
        Fixture fixture = new Fixture("EXPERT");
        fixture.parameters.put("userId", "999");
        DashboardController controller = new DashboardController(
            new ExpertDashboardService() {
                @Override
                public ExpertDashboardDTO loadDashboard(int expertId, String semesterId, String subjectId) {
                    assertEquals(42, expertId);
                    return ExpertDashboardDTO.empty();
                }
            }
        );
        controller.doGet(fixture.request, fixture.response);
        assertEquals("/WEB-INF/views/dashboard/expertdashboard.jsp", fixture.forward);
        assertNotNull(fixture.attributes.get("dashboard"));
        assertEquals("Expert Example", fixture.attributes.get("expertName"));
        assertEquals(false, fixture.attributes.get("templateLibrary"));
    }

    @Test
    public void dashboardAndTemplateLibraryUseSeparateViews() throws Exception {
        for (String path : new String[] { "/dashboard", "/expert/dashboard", "/expert/templates" }) {
            Fixture fixture = new Fixture("EXPERT");
            fixture.path = path;
            fixture.parameters.put("semesterId", "10");
            fixture.parameters.put("subjectId", "100");
            DashboardController controller = new DashboardController(
                new ExpertDashboardService() {
                    @Override
                    public ExpertDashboardDTO loadDashboard(int id, String semester, String subject) {
                        assertEquals(42, id);
                        assertEquals("10", semester);
                        assertEquals("100", subject);
                        return ExpertDashboardDTO.empty();
                    }
                }
            );
            controller.doGet(fixture.request, fixture.response);
            assertEquals(
                "/expert/templates".equals(path)
                    ? "/WEB-INF/views/dashboard/expert-template-library.jsp"
                    : "/WEB-INF/views/dashboard/expertdashboard.jsp",
                fixture.forward
            );
            assertEquals("/expert/templates".equals(path), fixture.attributes.get("templateLibrary"));
            assertEquals(
                "/expert/templates".equals(path) ? "templates" : "dashboard",
                fixture.attributes.get("expertActivePage")
            );
        }
        String[] mappings = DashboardController.class
            .getAnnotation(jakarta.servlet.annotation.WebServlet.class)
            .urlPatterns();
        assertTrue(Arrays.asList(mappings).contains("/expert/dashboard"));
        assertTrue(Arrays.asList(mappings).contains("/expert/templates"));
    }

    @Test
    public void otherRolesCannotAccessExpertDashboard() throws Exception {
        for (String path : new String[] { "/expert/dashboard", "/expert/templates" }) {
            for (String role : new String[] { "STUDENT", "TEACHER", "ADMIN" }) {
                Fixture fixture = new Fixture(role);
                fixture.path = path;
                new DashboardController().doGet(fixture.request, fixture.response);
                assertEquals(403, fixture.status);
                assertNull(fixture.forward);
            }
        }
    }

    @Test
    public void unauthenticatedUserIsRedirectedToLogin() throws Exception {
        for (String path : new String[] { "/expert/dashboard", "/expert/templates" }) {
            Fixture fixture = new Fixture(null);
            fixture.path = path;
            new DashboardController().doGet(fixture.request, fixture.response);
            assertEquals("/ams/auth/login", fixture.redirect);
        }
    }

    @Test
    public void databaseFailureIsNotPresentedAsEmptySuccess() throws Exception {
        Fixture fixture = new Fixture("EXPERT");
        DashboardController controller = new DashboardController(
            new ExpertDashboardService() {
                @Override
                public ExpertDashboardDTO loadDashboard(int id, String semester, String subject) throws SQLException {
                    throw new SQLException("Test failure");
                }
            }
        );
        controller.init(fixture.config);
        controller.doGet(fixture.request, fixture.response);
        assertEquals(503, fixture.status);
        assertNotNull(fixture.attributes.get("loadError"));
    }

    @Test
    public void templateUpdateRequiresCsrf() throws Exception {
        Fixture fixture = new Fixture("EXPERT");
        fixture.parameters.put("csrfToken", "forged");
        fixture.parameters.put("id", "7");
        new ExpertTemplateController().doPost(fixture.request, fixture.response);
        assertEquals(403, fixture.status);
    }

    @Test
    public void templateOutsideAssignmentIsNotFound() throws Exception {
        Fixture fixture = new Fixture("EXPERT");
        fixture.parameters.put("id", "7");
        ExpertTemplateController controller = new ExpertTemplateController(
            new ExpertTemplateService() {
                @Override
                public ExpertTemplateDTO findTemplate(int expertId, int templateId) {
                    return null;
                }
            }
        );
        controller.doGet(fixture.request, fixture.response);
        assertEquals(404, fixture.status);
    }

    @Test
    public void validTemplateUpdateKeepsOwnershipOnServer() throws Exception {
        Fixture fixture = new Fixture("EXPERT");
        fixture.parameters.put("id", "7");
        fixture.parameters.put("expertId", "999");
        ExpertTemplateController controller = new ExpertTemplateController(
            new ExpertTemplateService() {
                @Override
                public ExpertTemplateDTO findTemplate(int expertId, int templateId) {
                    assertEquals(42, expertId);
                    return new ExpertTemplateDTO(
                        7,
                        1,
                        "SWP391",
                        "Project",
                        "Template",
                        "",
                        "",
                        "DRAFT",
                        "",
                        LocalDateTime.now()
                    );
                }

                @Override
                public boolean updateTemplate(
                    int expertId,
                    int templateId,
                    String name,
                    String description,
                    String rubric,
                    String status
                ) {
                    assertEquals(42, expertId);
                    assertEquals(7, templateId);
                    return true;
                }
            }
        );
        controller.doPost(fixture.request, fixture.response);
        assertEquals("/ams/expert/template?id=7&saved=1", fixture.redirect);
    }

    private static class Fixture {

        private String path = "/expert/dashboard";
        private final Map<String, Object> sessionValues = new HashMap<>();
        private final Map<String, Object> attributes = new HashMap<>();
        private final Map<String, String> parameters = new HashMap<>();
        private int status;
        private String redirect;
        private String forward;
        private final HttpServletRequest request;
        private final HttpServletResponse response;
        private final ServletConfig config;

        private Fixture(String role) {
            if (role != null) {
                User user = new User();
                user.setId(42);
                user.setRole(role);
                user.setUsername("expert");
                user.setFullName("Expert Example");
                sessionValues.put("user", new SessionUserDTO(user));
            }
            sessionValues.put("csrfToken", "valid");
            parameters.put("csrfToken", "valid");
            HttpSession session = proxy(HttpSession.class, (object, method, args) -> {
                if (method.getName().equals("getAttribute")) return sessionValues.get(args[0]);
                if (method.getName().equals("setAttribute")) sessionValues.put((String) args[0], args[1]);
                return null;
            });
            RequestDispatcher dispatcher = proxy(RequestDispatcher.class, (object, method, args) -> null);
            request = proxy(HttpServletRequest.class, (object, method, args) -> {
                switch (method.getName()) {
                    case "getSession":
                        return session;
                    case "getServletPath":
                        return path;
                    case "getContextPath":
                        return "/ams";
                    case "getParameter":
                        return parameters.get(args[0]);
                    case "getAttribute":
                        return attributes.get(args[0]);
                    case "setAttribute":
                        attributes.put((String) args[0], args[1]);
                        return null;
                    case "getRequestDispatcher":
                        forward = (String) args[0];
                        return dispatcher;
                    default:
                        return null;
                }
            });
            response = proxy(HttpServletResponse.class, (object, method, args) -> {
                if (method.getName().equals("sendError") || method.getName().equals("setStatus")) status =
                    (Integer) args[0];
                if (method.getName().equals("sendRedirect")) redirect = (String) args[0];
                return null;
            });
            ServletContext context = proxy(ServletContext.class, (object, method, args) -> null);
            config = proxy(ServletConfig.class, (object, method, args) -> {
                if (method.getName().equals("getServletContext")) return context;
                if (method.getName().equals("getServletName")) return "ExpertControllerTest";
                return null;
            });
        }
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class[] { type }, handler));
    }
}
