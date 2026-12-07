package com.example.ams.controller;

import com.example.ams.dao.AssignmentDAO;
import com.example.ams.dao.ClassDAO;
import com.example.ams.dto.ActivityDTO;
import com.example.ams.dto.AdminDashboardDTO;
import com.example.ams.dto.ExpertDashboardDTO;
import com.example.ams.dto.SessionUserDTO;
import com.example.ams.dto.StudentClassGroupDTO;
import com.example.ams.dto.TaskDTO;
import com.example.ams.entity.Assignment;
import com.example.ams.entity.ClassEntity;
import com.example.ams.service.AdminDashboardService;
import com.example.ams.service.ExpertDashboardService;
import com.example.ams.service.TaskService;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@WebServlet(
    urlPatterns = { "/dashboard", "/student/dashboard", "/admin/dashboard", "/expert/dashboard", "/expert/templates" }
)
public class DashboardController extends HttpServlet {

    private final TaskService taskService = TaskService.INSTANCE;
    private final ClassDAO classDAO = new ClassDAO();
    private final AssignmentDAO assignmentDAO = new AssignmentDAO();
    private final AdminDashboardService adminDashboardService = new AdminDashboardService();
    private final ExpertDashboardService expertDashboardService;

    public DashboardController() {
        this(new ExpertDashboardService());
    }

    DashboardController(ExpertDashboardService expertDashboardService) {
        this.expertDashboardService = expertDashboardService;
    }

    /**
     * Diem vao chung cho dashboard cua ADMIN, EXPERT, TEACHER va STUDENT
     * Kiem tra phien/vai tro, chon ham nap du lieu va forward toi JSP tuong ung
     * /expert/templates dùng trang riêng cho thư viện template.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/expert/dashboard".equals(path) || "/expert/templates".equals(path)) {
            handleExpertDashboard(req, resp);
            return;
        }
        if ("/admin/dashboard".equals(path)) {
            handleAdminDashboard(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        int userId = 0;
        String role = null;
        Object userObj = session != null ? session.getAttribute("user") : null;
        if (userObj instanceof SessionUserDTO safeUser) {
            userId = safeUser.getId();
            role = safeUser.getRole();
        } else if (userObj instanceof com.example.ams.entity.User u && u.getId() != null) {
            userId = u.getId();
            role = u.getRole();
        }
        if (role == null && session != null) {
            role = (String) session.getAttribute("userRole");
        }
        if (userId == 0 && session != null && session.getAttribute("userId") != null) {
            Object sId = session.getAttribute("userId");
            if (sId instanceof Number num) {
                userId = num.intValue();
            } else {
                try {
                    userId = Integer.parseInt(sId.toString());
                } catch (Exception ignored) {}
            }
        }

        if (userId == 0 && role == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (isAdmin(role)) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }

        // Cung xu ly dashboard Expert tai Controller nay, khong chuyen sang Controller rieng
        if ("EXPERT".equalsIgnoreCase(role)) {
            handleExpertDashboard(req, resp);
            return;
        }

        if (isTeacher(role)) {
            loadTeacherStats(req, userId);
            req.setAttribute("isTeacherOrAdmin", true);
            req.getRequestDispatcher("/WEB-INF/views/dashboard/teacherdashboard.jsp").forward(req, resp);
            return;
        }

        // Mặc định hiển thị dashboard của sinh viên.
        loadStudentStats(req, userId);
        req.setAttribute("isTeacherOrAdmin", false);
        req.getRequestDispatcher("/WEB-INF/views/dashboard/studentdashboard.jsp").forward(req, resp);
    }

    /**
     * Kiem tra Expert, chuan bi header va doc bo loc hoc ky/mon
     * Goi Service nap so lieu; bo loc sai tra 400, loi database tra 503 kem thong bao
     * headerexpert.jsp / trinh duyet --> DashboardController.java --> ExpertDashboardService.java
     * ExpertDashboardService.java --> expertdashboard.jsp (dashboard va du lieu header)
     */
    private void handleExpertDashboard(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException
    {
        // author: HuyLQ
        // Kiểm tra Expert và tải dữ liệu tổng quan theo học kỳ, môn học.
        Object currentUser = req.getAttribute("currentUser");
        HttpSession session = req.getSession(false);
        if (!(currentUser instanceof SessionUserDTO) && session != null) {
            currentUser = session.getAttribute("user");
        }
        if (!(currentUser instanceof SessionUserDTO)) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        SessionUserDTO expert = (SessionUserDTO) currentUser;
        if (!"EXPERT".equalsIgnoreCase(expert.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String name = expert.getFullName();
        if (name == null || name.isBlank()) {
            name = expert.getUsername();
        }
        if (name == null || name.isBlank()) {
            name = "Expert";
        }
        req.setAttribute("expertName", name);
        req.setAttribute("expertInitial", name.substring(0, 1).toUpperCase(java.util.Locale.ROOT));
        req.setAttribute(
            "expertToday",
            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        );
        AuthFormUtil.csrf(req.getSession());
        resp.setHeader("Cache-Control", "no-store");
        boolean library = "/expert/templates".equals(req.getServletPath());
        req.setAttribute("templateLibrary", library);
        if (library) {
            req.setAttribute("expertActivePage", "templates");
        } else {
            req.setAttribute("expertActivePage", "dashboard");
        }
        try {
            ExpertDashboardDTO dashboard = expertDashboardService.loadDashboard(
                expert.getId(),
                req.getParameter("semesterId"),
                req.getParameter("subjectId")
            );
            req.setAttribute("dashboard", dashboard);
        } catch (IllegalArgumentException error) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, error.getMessage());
            return;
        } catch (SQLException error) {
            log("Expert dashboard could not be loaded", error);
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            req.setAttribute("dashboard", ExpertDashboardDTO.empty());
            req.setAttribute("loadError", "Unable to load data. Please try again later.");
        }
        req.getRequestDispatcher(
            library
                ? "/WEB-INF/views/dashboard/expert-template-library.jsp"
                : "/WEB-INF/views/dashboard/expertdashboard.jsp"
        ).forward(req, resp);
    }

    /** Xác định vai trò quản trị để dashboard chuyển sang khu vực admin. */
    private boolean isAdmin(String role) {
        return "ADMIN".equalsIgnoreCase(role);
    }

    /**
     * Xác định giảng viên để chọn dashboard lớp học thay cho dashboard sinh viên.
     */
    private boolean isTeacher(String role) {
        return "TEACHER".equalsIgnoreCase(role);
    }

    /**
     * [Teacher Dashboard] Nạp tổng lớp, phân bố trạng thái lớp, tổng sinh viên, số bài tập và tối đa 5
     * lớp gần đây dành cho giảng viên.
     * Hai nhóm truy vấn được xử lý độc lập để lỗi thống kê bài tập không làm mất
     * thống kê lớp.
     *
     * @author QuynhDNHE194681
     */
    private void loadTeacherStats(HttpServletRequest req, int teacherId) {
        // --- Phần 1: Thống kê lớp học từ ClassDAO ---
        try {
            List<ClassEntity> allClasses = classDAO.findByTeacher(teacherId);
            if (allClasses == null) {
                allClasses = new ArrayList<>();
            }

            int totalClasses = allClasses.size();
            int activeClasses = 0;
            int plannedClasses = 0;
            int completedClasses = 0;
            int totalStudents = 0;

            for (ClassEntity c : allClasses) {
                if (c == null) continue;
                String status = c.getStatus() != null ? c.getStatus().trim().toUpperCase() : "";
                if ("ACTIVE".equals(status)) activeClasses++;
                else if ("PLANNED".equals(status) || "CREATED".equals(status)) plannedClasses++;
                else if ("COMPLETED".equals(status) || "CLOSED".equals(status)) completedClasses++;
                totalStudents += c.getStudentCount();
            }

            List<ClassEntity> recentClasses = allClasses
                .stream()
                .filter(Objects::nonNull)
                .limit(5)
                .collect(Collectors.toList());

            req.setAttribute("totalClasses", totalClasses);
            req.setAttribute("activeClasses", activeClasses);
            req.setAttribute("activeClassesCount", (long) activeClasses);
            req.setAttribute("plannedClasses", plannedClasses);
            req.setAttribute("completedClasses", completedClasses);
            req.setAttribute("createdClasses", plannedClasses);
            req.setAttribute("closedClasses", completedClasses);
            req.setAttribute("totalStudents", totalStudents);
            req.setAttribute("recentClasses", recentClasses);
        } catch (Exception e) {
            getServletContext().log("Dashboard teacher stats could not be loaded", e);
            req.setAttribute("totalClasses", 0);
            req.setAttribute("activeClasses", 0);
            req.setAttribute("activeClassesCount", 0L);
            req.setAttribute("plannedClasses", 0);
            req.setAttribute("completedClasses", 0);
            req.setAttribute("createdClasses", 0);
            req.setAttribute("closedClasses", 0);
            req.setAttribute("totalStudents", 0);
            req.setAttribute("recentClasses", List.of());
        }

        // --- Phần 2: Đếm bài tập riêng để lỗi truy vấn không làm mất thống kê lớp ---
        try {
            int count = assignmentDAO.countByTeacher(teacherId);
            req.setAttribute("assignmentsCount", count);
        } catch (Exception e) {
            getServletContext().log("Dashboard teacher assignments could not be loaded", e);
            req.setAttribute("assignmentsCount", 0);
        }
    }

    /** HuyLQ update: Nap lop nhom thong ke task va nam task cap nhat gan nhat cho student dashboard */
    private void loadStudentStats(HttpServletRequest req, int studentId) {
        try {
            req.setAttribute("studentClassGroups", classDAO.findStudentClassGroups(studentId));
        } catch (Exception e) {
            getServletContext().log("Dashboard student class/group information could not be loaded", e);
            req.setAttribute("studentClassGroups", List.<StudentClassGroupDTO>of());
        }

        List<TaskDTO> allTasks = new ArrayList<>();
        try {
            List<TaskDTO> tasks = taskService.getTasksByStudent(studentId, null, null, null);
            if (tasks != null) {
                allTasks = tasks;
            }
        } catch (Exception e) {
            getServletContext().log("Dashboard student stats could not be loaded", e);
        }

        long totalCount = allTasks.size();
        long pendingCount = countByStatus(allTasks, "PENDING");
        long inProgressCount = countByStatus(allTasks, "IN_PROGRESS");
        long completedCount = countByStatus(allTasks, "COMPLETED");

        int completionRate = totalCount > 0 ? (int) Math.round((completedCount * 100.0) / totalCount) : 0;

        List<TaskDTO> recentTasks = allTasks
            .stream()
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(TaskDTO::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
            .limit(5)
            .collect(Collectors.toList());

        req.setAttribute("totalCount", totalCount);
        req.setAttribute("pendingCount", pendingCount);
        req.setAttribute("inProgressCount", inProgressCount);
        req.setAttribute("completedCount", completedCount);
        req.setAttribute("completionRate", completionRate);
        req.setAttribute("recentTasks", recentTasks);
    }

    /**
     * Đếm task theo trạng thái không phân biệt chữ hoa/thường; danh sách rỗng/null
     * cho kết quả 0.
     */
    private long countByStatus(List<TaskDTO> tasks, String status) {
        if (tasks == null) {
            return 0L;
        }
        return tasks
            .stream()
            .filter(Objects::nonNull)
            .filter(t -> status.equalsIgnoreCase(t.getStatus()))
            .count();
    }

    /** Kiểm tra quyền admin, lấy dữ liệu thống kê và hiển thị admin dashboard. */
    private void handleAdminDashboard(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException
    {
        HttpSession session = req.getSession(false);
        String role = session != null ? (String) session.getAttribute("userRole") : null;
        if (!"ADMIN".equalsIgnoreCase(role)) {
            resp.sendRedirect(req.getContextPath() + "/dashboard?error=access-denied");
            return;
        }
        boolean systemOk = true;
        AdminDashboardDTO stats;
        List<ActivityDTO> activities;
        try {
            stats = adminDashboardService.getStats();
            activities = adminDashboardService.getRecentActivities();
        } catch (Exception e) {
            getServletContext().log("Admin dashboard: cannot load data", e);
            systemOk = false;
            stats = AdminDashboardDTO.empty();
            activities = List.of();
        }
        String googleClientId = AppConfig.get("google.client.id");

        req.setAttribute("stats", stats);
        req.setAttribute("activities", activities);
        req.setAttribute("systemOk", systemOk);
        req.setAttribute("googleConfigured", googleClientId != null && !googleClientId.isBlank());
        req.getRequestDispatcher("/WEB-INF/views/dashboard/admindashboard.jsp").forward(req, resp);
    }
}
