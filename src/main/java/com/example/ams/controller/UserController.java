package com.example.ams.controller;

import com.example.ams.dao.AuditLogDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.dto.AdminUserDTO;
import com.example.ams.entity.AuditLog;
import com.example.ams.entity.User;
import com.example.ams.util.AuthFormUtil;
import com.example.ams.util.PasswordUtil;
import com.example.ams.util.RegisterValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Quản lý toàn bộ vòng đời của người dùng (User):
 * - Danh sách, tìm kiếm, phân trang và cập nhật trạng thái nhanh (/admin/users)
 * - Xem chi tiết và chỉnh sửa thông tin người dùng (/admin/users/detail)
 * - Tạo mới người dùng (/admin/users/new)
 */
@WebServlet(urlPatterns = {
        "/admin/users",
        "/admin/users/detail",
        "/admin/users/edit",
        "/admin/users/new"
})
public class UserController extends HttpServlet {

    private static final int PAGE_SIZE = 10;
    private static final Set<String> ROLES = Set.of("ADMIN", "EXPERT", "TEACHER", "STUDENT");
    private static final Set<String> STATUSES = Set.of("ACTIVE", "INACTIVE", "PENDING", "LOCKED");
    private static final Set<String> CHANGEABLE_STATUSES = Set.of("ACTIVE", "INACTIVE");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserDAO userDAO = new UserDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/admin/users/edit".equals(path)) {
            handleEditGet(req, resp);
        } else if ("/admin/users/detail".equals(path)) {
            handleDetailGet(req, resp);
        } else if ("/admin/users/new".equals(path)) {
            handleNewGet(req, resp);
        } else {
            handleListGet(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/admin/users/edit".equals(path)) {
            handleEditPost(req, resp);
        } else if ("/admin/users/detail".equals(path)) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        } else if ("/admin/users/new".equals(path)) {
            handleNewPost(req, resp);
        } else {
            handleListPost(req, resp);
        }
    }

    // =========================================================================
    // 1. USER LIST (/admin/users)
    // =========================================================================

    private void handleListGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        String search = trimToNull(req.getParameter("q"));
        String role = normalizeFilter(req.getParameter("role"), ROLES);
        String status = normalizeFilter(req.getParameter("status"), STATUSES);
        int requestedPage = parsePositiveInt(req.getParameter("page"), 1);
        HttpSession session = req.getSession();
        req.setAttribute("csrfToken", AuthFormUtil.csrf(session));

        try {
            long totalUsers = userDAO.countAdminUsers(search, role, status);
            int pageCount = Math.max(1, (int) ((totalUsers + PAGE_SIZE - 1) / PAGE_SIZE));
            int page = Math.min(requestedPage, pageCount);
            List<AdminUserDTO> users = userDAO.findAdminUsers(
                    search, role, status, (page - 1) * PAGE_SIZE, PAGE_SIZE);
            req.setAttribute("users", users);
            req.setAttribute("totalUsers", totalUsers);
            req.setAttribute("page", page);
            req.setAttribute("pageCount", pageCount);
            req.setAttribute("firstResult", totalUsers == 0 ? 0 : (page - 1) * PAGE_SIZE + 1);
            req.setAttribute("lastResult", Math.min((long) page * PAGE_SIZE, totalUsers));
            req.setAttribute("search", search == null ? "" : search);
            req.setAttribute("selectedRole", role == null ? "ALL" : role);
            req.setAttribute("selectedStatus", status == null ? "ALL" : status);
        } catch (SQLException e) {
            getServletContext().log("Admin user list could not be loaded", e);
            req.setAttribute("loadError", "Could not load accounts right now. Please try again.");
        }

        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }

    private void handleListPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        int userId = parsePositiveInt(req.getParameter("userId"), -1);
        String targetStatus = normalizeFilter(req.getParameter("targetStatus"), CHANGEABLE_STATUSES);
        HttpSession session = req.getSession(false);
        if (!AuthFormUtil.validCsrf(session, req.getParameter("csrfToken"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Form expired. Reload the account list and try again.");
            return;
        }
        Object sessionUserId = session.getAttribute("userId");
        String result = "updated";

        if (userId < 1 || targetStatus == null) {
            result = "invalid";
        } else if (targetStatus.equals("INACTIVE") && sessionUserId instanceof Number
                && ((Number) sessionUserId).intValue() == userId) {
            result = "self";
        } else {
            try {
                if (!userDAO.updateAdminUserStatus(userId, targetStatus)) {
                    result = "unchanged";
                } else {
                    recordActivity(session, userId, "Account status updated",
                            "Account #" + userId + " status changed to " + targetStatus + ".");
                }
            } catch (SQLException e) {
                getServletContext().log("Admin user status could not be updated", e);
                result = "error";
            }
        }

        StringBuilder redirect = new StringBuilder(req.getContextPath()).append("/admin/users?result=").append(result);
        appendQueryParam(redirect, "q", req.getParameter("q"));
        appendQueryParam(redirect, "role", req.getParameter("role"));
        appendQueryParam(redirect, "status", req.getParameter("status"));
        appendQueryParam(redirect, "page", req.getParameter("page"));
        resp.sendRedirect(redirect.toString());
    }

    // =========================================================================
    // 2. USER DETAIL (/admin/users/detail)
    // =========================================================================

    private void handleDetailGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        int userId = parsePositiveInt(req.getParameter("id"), -1);
        if (userId < 1) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            AdminUserDTO user = userDAO.findAdminUserById(userId);
            if (user == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("account", user);
            req.getRequestDispatcher("/WEB-INF/views/admin/user-detail.jsp").forward(req, resp);
        } catch (SQLException e) {
            getServletContext().log("Admin user details could not be loaded", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Could not load account details right now.");
        }
    }

    private void handleEditGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        int userId = parsePositiveInt(req.getParameter("id"), -1);
        if (userId < 1) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            AdminUserDTO user = userDAO.findAdminUserById(userId);
            if (user == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("account", user);
            req.setAttribute("csrfToken", AuthFormUtil.csrf(req.getSession()));
            req.getRequestDispatcher("/WEB-INF/views/admin/user-edit.jsp").forward(req, resp);
        } catch (SQLException e) {
            getServletContext().log("Admin account edit form could not be loaded", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Could not load the account edit form right now.");
        }
    }

    private void handleEditPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        HttpSession session = req.getSession(false);
        if (!AuthFormUtil.validCsrf(session, req.getParameter("csrfToken"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Form expired. Reload and try again.");
            return;
        }

        int userId = parsePositiveInt(req.getParameter("userId"), -1);
        if (userId < 1) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            AdminUserDTO existing = userDAO.findAdminUserById(userId);
            if (existing == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String action = req.getParameter("action");
            if ("save".equals(action)) {
                updateAccount(req, resp, session, existing);
            } else if ("status".equals(action)) {
                updateAccountStatus(req, resp, session, existing);
            } else {
                redirectDetail(req, resp, userId, "invalid");
            }
        } catch (SQLException e) {
            getServletContext().log("Admin could not update account " + userId, e);
            if ("save".equals(req.getParameter("action")) && "23505".equals(e.getSQLState())) {
                showDetailForm(req, resp, userId, "Username or email is already registered.");
                return;
            }
            redirectDetail(req, resp, userId, "error");
        }
    }

    private void updateAccount(HttpServletRequest req, HttpServletResponse resp, HttpSession session,
                               AdminUserDTO existing) throws SQLException, ServletException, IOException {
        String fullName = trim(req.getParameter("fullName"));
        String username = trim(req.getParameter("username"));
        String email = trim(req.getParameter("email")).toLowerCase(Locale.ROOT);
        String role = trim(req.getParameter("role")).toUpperCase(Locale.ROOT);
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");
        if (newPassword == null) newPassword = "";
        if (confirmPassword == null) confirmPassword = "";

        req.setAttribute("formFullName", fullName);
        req.setAttribute("formUsername", username);
        req.setAttribute("formEmail", email);
        req.setAttribute("formRole", role);

        if (!RegisterValidationUtil.fullName(fullName)) {
            showDetailForm(req, resp, existing.getId(), "Enter a full name of up to 100 characters.");
            return;
        }
        if (!RegisterValidationUtil.username(username)) {
            showDetailForm(req, resp, existing.getId(), "Username must contain 3–50 English letters or numbers.");
            return;
        }
        if (email.length() > 100 || !EMAIL.matcher(email).matches()) {
            showDetailForm(req, resp, existing.getId(), "Enter a valid email address of up to 100 characters.");
            return;
        }
        if (!ROLES.contains(role)) {
            showDetailForm(req, resp, existing.getId(), "Choose a valid account role.");
            return;
        }
        if (isCurrentUser(session, existing.getId()) && !"ADMIN".equals(role)) {
            showDetailForm(req, resp, existing.getId(), "You cannot remove your own administrator role.");
            return;
        }

        String passwordHash = null;
        if (!newPassword.isEmpty() || !confirmPassword.isEmpty()) {
            if (!newPassword.equals(confirmPassword)) {
                showDetailForm(req, resp, existing.getId(), "New password and confirmation do not match.");
                return;
            }
            if (!RegisterValidationUtil.password(newPassword)) {
                showDetailForm(req, resp, existing.getId(),
                        "Password must be 8–32 characters and include uppercase, lowercase, and a number.");
                return;
            }
            passwordHash = PasswordUtil.hash(newPassword);
        }

        if (!userDAO.updateAdminUser(existing.getId(), username, email, fullName, role, passwordHash)) {
            redirectDetail(req, resp, existing.getId(), "missing");
            return;
        }
        recordActivity(session, existing.getId(), passwordHash == null ? "Account updated" : "Account and password updated",
                "Updated account " + username + " (" + role + ")"
                        + (passwordHash == null ? "." : " and reset its password."));
        redirectDetail(req, resp, existing.getId(), "saved");
    }

    private void updateAccountStatus(HttpServletRequest req, HttpServletResponse resp, HttpSession session,
                                     AdminUserDTO existing) throws SQLException, IOException {
        String targetStatus = trim(req.getParameter("targetStatus")).toUpperCase(Locale.ROOT);
        if (!CHANGEABLE_STATUSES.contains(targetStatus)) {
            redirectDetail(req, resp, existing.getId(), "invalid");
            return;
        }
        if (isCurrentUser(session, existing.getId()) && !"ACTIVE".equals(targetStatus)) {
            redirectDetail(req, resp, existing.getId(), "self");
            return;
        }
        if (!userDAO.updateAdminUserStatus(existing.getId(), targetStatus)) {
            redirectDetail(req, resp, existing.getId(), "unchanged");
            return;
        }
        recordActivity(session, existing.getId(), "Account status updated",
                "Account " + existing.getUsername() + " status changed to " + targetStatus + ".");
        redirectDetail(req, resp, existing.getId(), "status");
    }

    private void showDetailForm(HttpServletRequest req, HttpServletResponse resp, int userId, String error)
            throws ServletException, IOException {
        try {
            AdminUserDTO account = userDAO.findAdminUserById(userId);
            if (account == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("account", account);
            req.setAttribute("csrfToken", AuthFormUtil.csrf(req.getSession()));
            req.setAttribute("error", error);
            req.getRequestDispatcher("/WEB-INF/views/admin/user-edit.jsp").forward(req, resp);
        } catch (SQLException e) {
            getServletContext().log("Admin user details could not be reloaded", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Could not load account details right now.");
        }
    }

    private void redirectDetail(HttpServletRequest req, HttpServletResponse resp, int userId, String result)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + "/admin/users/edit?id=" + userId + "&result=" + result);
    }

    // =========================================================================
    // 3. NEW USER (/admin/users/new)
    // =========================================================================

    private void handleNewGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        req.setAttribute("csrfToken", AuthFormUtil.csrf(req.getSession()));
        req.setAttribute("fullName", "");
        req.setAttribute("username", "");
        req.setAttribute("email", "");
        req.setAttribute("role", "STUDENT");
        req.setAttribute("status", "ACTIVE");
        req.getRequestDispatcher("/WEB-INF/views/admin/user-new.jsp").forward(req, resp);
    }

    private void handleNewPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        HttpSession session = req.getSession(false);
        if (!AuthFormUtil.validCsrf(session, req.getParameter("csrfToken"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Form expired. Reload and try again.");
            return;
        }

        String fullName = trim(req.getParameter("fullName"));
        String username = trim(req.getParameter("username"));
        String email = trim(req.getParameter("email")).toLowerCase(Locale.ROOT);
        String role = req.getParameter("role") == null
                ? "" : req.getParameter("role").trim().toUpperCase(Locale.ROOT);
        String status = req.getParameter("status") == null
                ? "ACTIVE" : req.getParameter("status").trim().toUpperCase(Locale.ROOT);
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        req.setAttribute("fullName", fullName);
        req.setAttribute("username", username);
        req.setAttribute("email", email);
        req.setAttribute("role", role);
        req.setAttribute("status", status);
        req.setAttribute("csrfToken", AuthFormUtil.csrf(session));

        String validationError = validateNewUser(fullName, username, email, role, status, password, confirmPassword);
        if (validationError != null) {
            showNewUserForm(req, resp, validationError);
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setRole(role);
        user.setStatus(status);
        user.setPassword(PasswordUtil.hash(password));

        try {
            int createdUserId = userDAO.createAdminUser(user);
            if (createdUserId < 1) {
                getServletContext().log("Admin user creation returned no generated account ID");
                showNewUserForm(req, resp, "Could not create the account. Please try again.");
                return;
            }
            recordActivity(session, createdUserId, "Account created",
                    username + " was created with role " + role + ".");
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                showNewUserForm(req, resp, "Username or email is already registered.");
                return;
            }
            getServletContext().log("Admin could not create a user account", e);
            showNewUserForm(req, resp, "Could not create the account right now. Please try again.");
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/admin/users?result=created");
    }

    private String validateNewUser(String fullName, String username, String email, String role,
                                   String status, String password, String confirmPassword) {
        if (!RegisterValidationUtil.fullName(fullName)) {
            return "Enter a full name of up to 100 characters.";
        }
        if (!RegisterValidationUtil.username(username)) {
            return "Username must contain 3–50 English letters or numbers.";
        }
        if (email == null || email.length() > 100 || !EMAIL.matcher(email).matches()) {
            return "Enter a valid email address of up to 100 characters.";
        }
        if (!ROLES.contains(role)) {
            return "Choose a valid account role.";
        }
        if (!CHANGEABLE_STATUSES.contains(status)) {
            return "Choose a valid account status.";
        }
        if (!RegisterValidationUtil.password(password)) {
            return "Password must be 8–32 characters and include uppercase, lowercase, and a number.";
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        return null;
    }

    private void showNewUserForm(HttpServletRequest req, HttpServletResponse resp, String error)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.getRequestDispatcher("/WEB-INF/views/admin/user-new.jsp").forward(req, resp);
    }

    // =========================================================================
    // SHARED UTILITY METHODS
    // =========================================================================

    private void recordActivity(HttpSession session, int targetId, String action, String detail) {
        Object actorId = session.getAttribute("userId");
        if (!(actorId instanceof Number)) return;
        try {
            AuditLog log = new AuditLog();
            log.setUserId(((Number) actorId).intValue());
            log.setAction(action);
            log.setTargetEntity("USER");
            log.setTargetId(targetId);
            log.setDetail(detail);
            auditLogDAO.save(log);
        } catch (SQLException e) {
            getServletContext().log("Could not record account activity: " + action, e);
        }
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && "ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole"));
    }

    private boolean isCurrentUser(HttpSession session, int userId) {
        Object sessionUserId = session.getAttribute("userId");
        return sessionUserId instanceof Number && ((Number) sessionUserId).intValue() == userId;
    }

    private String normalizeFilter(String value, Set<String> allowed) {
        if (value == null || value.isBlank() || "ALL".equalsIgnoreCase(value)) {
            return null;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return allowed.contains(normalized) ? normalized : null;
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private int parsePositiveInt(String value, int fallback) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed > 0 ? parsed : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.strip();
    }

    private void appendQueryParam(StringBuilder url, String name, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        url.append('&').append(name).append('=')
                .append(java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
    }
}
