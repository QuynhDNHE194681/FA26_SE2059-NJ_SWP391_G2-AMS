package com.example.ams.controller;

import com.example.ams.dao.AdminSettingsDAO;
import com.example.ams.dao.SubjectExpertDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.entity.Subject;
import com.example.ams.entity.User;
import com.example.ams.service.AuthService;
import com.example.ams.util.AppConfig;
import com.example.ams.util.AuthFormUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Controller xử lý cài đặt hệ thống và cài đặt người dùng:
 * - Cài đặt tài khoản cá nhân, thông tin & bảo mật (/settings)
 * - Cài đặt hệ thống: Quản lý môn học và học kỳ dành cho admin (/admin/settings/*)
 */
@WebServlet(urlPatterns = {
        "/admin/settings",
        "/admin/settings/subjects",
        "/admin/settings/subjects/detail",
        "/admin/settings/semesters",
        "/admin/settings/general"
})
public class SettingsController extends HttpServlet {

    private static final Pattern SUBJECT_CODE = Pattern.compile("[A-Za-z0-9-]{2,30}");

    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = AuthService.INSTANCE;
    private final AdminSettingsDAO adminSettingsDAO = new AdminSettingsDAO();
    private final SubjectExpertDAO subjectExpertDAO = new SubjectExpertDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handleAdminSettingsGet(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        handleAdminSettingsPost(req, resp);
    }

    // =========================================================================
    // ADMIN SYSTEM SETTINGS (/admin/settings/*)
    // =========================================================================

    private void handleAdminSettingsGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String path = req.getServletPath();
        if ("/admin/settings".equals(path)) {
            resp.sendRedirect(req.getContextPath() + "/admin/settings/general");
            return;
        }
        if ("/admin/settings/general".equals(path)) {
            HttpSession session = req.getSession();
            req.setAttribute("csrfToken", AuthFormUtil.csrf(session));
            req.setAttribute("generalSettings", generalSettings());
            req.setAttribute("adminActive", "general");
            req.getRequestDispatcher("/WEB-INF/views/admin/settings-general.jsp").forward(req, resp);
            return;
        }
        if ("/admin/settings/subjects/detail".equals(path)) {
            int subjectId;
            try {
                subjectId = Integer.parseInt(req.getParameter("id"));
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (subjectId < 1) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            try {
                Subject subject = adminSettingsDAO.findSubjectById(subjectId);
                if (subject == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("subject", subject);
                req.setAttribute("csrfToken", AuthFormUtil.csrf(req.getSession()));
                try {
                    req.setAttribute("assignedExperts", subjectExpertDAO.findAssignedExperts(subjectId));
                    req.setAttribute("availableExperts", subjectExpertDAO.findAvailableExperts(subjectId));
                    req.setAttribute("expertAssignmentsLoaded", true);
                } catch (SQLException e) {
                    getServletContext().log("Subject expert assignments could not be loaded", e);
                    req.setAttribute("expertLoadError", "Could not load expert assignments right now. Please try again.");
                }
            } catch (SQLException e) {
                getServletContext().log("Admin subject detail could not be loaded", e);
                req.setAttribute("loadError", "Could not load this subject right now.");
            }
            req.setAttribute("adminActive", "subjects");
            req.getRequestDispatcher("/WEB-INF/views/admin/settings-subject-detail.jsp").forward(req, resp);
            return;
        }
        boolean semesterPage = path.endsWith("/semesters");
        String search = trim(req.getParameter("q"));
        String category = trim(req.getParameter("category"));
        req.setAttribute("search", search);
        req.setAttribute("selectedCategory", category);

        HttpSession session = req.getSession();
        req.setAttribute("csrfToken", AuthFormUtil.csrf(session));
        try {
            if (semesterPage) {
                req.setAttribute("semesters", adminSettingsDAO.findSemesters(search));
            } else {
                req.setAttribute("subjects", adminSettingsDAO.findSubjects(search, category));
            }
        } catch (SQLException e) {
            getServletContext().log("Admin settings could not be loaded", e);
            req.setAttribute("loadError", semesterPage
                    ? "Could not load semesters. Check that the semesters table exists."
                    : "Could not load subjects right now.");
        }
        req.setAttribute("adminActive", semesterPage ? "semesters" : "subjects");
        req.getRequestDispatcher(semesterPage
                ? "/WEB-INF/views/admin/settings-semesters.jsp"
                : "/WEB-INF/views/admin/settings-subjects.jsp").forward(req, resp);
    }

    private void handleAdminSettingsPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        HttpSession session = req.getSession(false);
        if (!AuthFormUtil.validCsrf(session, req.getParameter("csrfToken"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Form expired. Reload settings and try again.");
            return;
        }

        String result;
        String action = trim(req.getParameter("action"));
        try {
            if ("saveGeneral".equals(action)) {
                result = saveGeneralSettings(req);
                resp.sendRedirect(req.getContextPath() + "/admin/settings/general?result=" + result);
                return;
            }
            switch (action) {
                case "createSubject" -> {
                    Subject subject = readSubject(req, session);
                    int subjectId = adminSettingsDAO.createSubject(subject);
                    if (subjectId < 1) throw new SQLException("Subject insert returned no ID");
                    resp.sendRedirect(req.getContextPath() + "/admin/settings/subjects/detail?id="
                            + subjectId + "&result=subject-created");
                    return;
                }
                case "revokeSubjectExpert" -> {
                    int subjectId = parsePositiveInt(req.getParameter("subjectId"));
                    int expertId = parsePositiveInt(req.getParameter("expertId"));
                    result = subjectId > 0 && expertId > 0 && subjectExpertDAO.revokeExpert(subjectId, expertId)
                            ? "expert-revoked" : "expert-assignment-not-found";
                }
                case "assignSubjectExpert" -> {
                    int subjectId = parsePositiveInt(req.getParameter("subjectId"));
                    int expertId = parsePositiveInt(req.getParameter("expertId"));
                    result = subjectId > 0 && expertId > 0 && subjectExpertDAO.assignExpert(subjectId, expertId)
                            ? "expert-assigned" : "invalid-expert";
                }
                case "createSemester" -> {
                    String name = trim(req.getParameter("semesterName"));
                    LocalDate start = LocalDate.parse(trim(req.getParameter("startDate")));
                    LocalDate end = LocalDate.parse(trim(req.getParameter("endDate")));
                    if (name.length() < 2 || name.length() > 80 || end.isBefore(start)) {
                        result = "invalid-semester";
                    } else {
                        boolean active = "true".equals(req.getParameter("active"));
                        if (adminSettingsDAO.createSemester(name, start, end, active) < 1) {
                            throw new SQLException("Semester insert returned no ID");
                        }
                        result = "semester-created";
                    }
                }
                case "activateSemester" -> {
                    int id = parsePositiveInt(req.getParameter("semesterId"));
                    result = id > 0 && adminSettingsDAO.activateSemester(id) ? "semester-activated" : "not-found";
                }
                default -> result = "invalid-action";
            }
        } catch (IllegalArgumentException e) {
            result = "invalid-input";
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                result = "duplicate";
            } else {
                getServletContext().log("Admin settings could not be saved", e);
                result = "error";
            }
        }
        if ("assignSubjectExpert".equals(action)
                || "revokeSubjectExpert".equals(action)) {
            int subjectId = parsePositiveInt(req.getParameter("subjectId"));
            resp.sendRedirect(req.getContextPath() + (subjectId > 0
                    ? "/admin/settings/subjects/detail?id=" + subjectId + "&result="
                    : "/admin/settings/subjects?result=") + result);
            return;
        }
        String destination = "createSubject".equals(action) ? "/admin/settings/subjects"
                : "/admin/settings/semesters";
        resp.sendRedirect(req.getContextPath() + destination + "?result=" + result);
    }

    private String saveGeneralSettings(HttpServletRequest req) {
        String timeout = trim(req.getParameter("sessionTimeout"));
        String attempts = trim(req.getParameter("maxLoginAttempts"));
        String lockout = trim(req.getParameter("lockoutMinutes"));
        String uploadMb = trim(req.getParameter("uploadMaxMb"));
        boolean mailNotify = "true".equals(req.getParameter("mailNotifyEnabled"));
        if (!timeout.matches("[1-9][0-9]{0,2}") || !attempts.matches("[1-9][0-9]{0,1}")
                || !lockout.matches("[1-9][0-9]{0,3}") || !uploadMb.matches("[1-9][0-9]{0,2}")) {
            return "invalid-input";
        }
        int timeoutValue = Integer.parseInt(timeout);
        int attemptsValue = Integer.parseInt(attempts);
        int lockoutValue = Integer.parseInt(lockout);
        int uploadValue = Integer.parseInt(uploadMb);
        if (timeoutValue > 480 || attemptsValue > 20 || lockoutValue > 1440 || uploadValue > 200) {
            return "invalid-input";
        }
        AppConfig.setOverride("app.session.timeout.minutes", timeout);
        AppConfig.setOverride("app.login.max.attempts", attempts);
        AppConfig.setOverride("app.login.lockout.minutes", lockout);
        AppConfig.setOverride("upload.max.mb", uploadMb);
        AppConfig.setOverride("app.mail.notify.enabled", mailNotify ? "true" : "false");
        return "general-saved";
    }

    private java.util.Map<String, String> generalSettings() {
        java.util.Map<String, String> settings = new java.util.LinkedHashMap<>();
        settings.put("sessionTimeout", String.valueOf(AppConfig.getInt("app.session.timeout.minutes", 30)));
        settings.put("maxLoginAttempts", String.valueOf(AppConfig.getInt("app.login.max.attempts", 5)));
        settings.put("lockoutMinutes", String.valueOf(AppConfig.getInt("app.login.lockout.minutes", 15)));
        settings.put("uploadMaxMb", String.valueOf(AppConfig.getInt("upload.max.mb", 25)));
        settings.put("mailNotifyEnabled", AppConfig.getBoolean("app.mail.notify.enabled", true) ? "true" : "false");
        return settings;
    }

    private Subject readSubject(HttpServletRequest req, HttpSession session) {
        String code = trim(req.getParameter("subjectCode")).toUpperCase();
        String name = trim(req.getParameter("subjectName"));
        String category = trim(req.getParameter("category"));
        String level = trim(req.getParameter("level"));
        String description = trim(req.getParameter("description"));
        String creditValue = trim(req.getParameter("credit"));
        Object actorId = session.getAttribute("userId");
        if (!(actorId instanceof Number)) throw new IllegalArgumentException("Missing admin ID");
        if (!SUBJECT_CODE.matcher(code).matches() || name.length() < 2 || name.length() > 150
                || category.length() > 50 || level.length() > 50 || description.length() > 1000) {
            throw new IllegalArgumentException("Invalid subject details");
        }
        Integer credit = null;
        if (!creditValue.isEmpty()) {
            credit = Integer.valueOf(creditValue);
            if (credit < 1 || credit > 60) throw new IllegalArgumentException("Invalid credit count");
        }
        Subject subject = new Subject();
        subject.setCreatedBy(((Number) actorId).intValue());
        subject.setSubjectCode(code);
        subject.setSubjectName(name);
        subject.setCategory(emptyToNull(category));
        subject.setLevel(emptyToNull(level));
        subject.setDescription(emptyToNull(description));
        subject.setCredit(credit);
        return subject;
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && "ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole"));
    }

    private String trim(String value) {
        return value == null ? "" : value.strip();
    }

    private String emptyToNull(String value) {
        return value.isEmpty() ? null : value;
    }

    private int parsePositiveInt(String value) {
        try {
            int id = Integer.parseInt(value);
            return id > 0 ? id : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
