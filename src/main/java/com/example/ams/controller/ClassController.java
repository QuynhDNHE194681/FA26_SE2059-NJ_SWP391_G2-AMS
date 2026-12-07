package com.example.ams.controller;

import com.example.ams.dao.UserDAO;
import com.example.ams.entity.ClassEntity;
import com.example.ams.entity.Group;
import com.example.ams.entity.Subject;
import com.example.ams.entity.User;
import com.example.ams.service.ClassService;
import com.example.ams.service.GroupService;
import com.example.ams.service.StudentService;
import com.example.ams.dto.StudentFormDTO;
import com.example.ams.dto.ImportResultDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller tập trung quản lý Class:
 *   - Expert: Tạo lớp, phân môn cho GV, phân GV, phân học kỳ qua /expert/class/*
 *   - Teacher: Chỉ xem lớp được phân công (Read-only thông tin lớp), CRUD sinh viên và nhóm qua /teacher/class/*
 *   - Student: Chỉ xem lớp mình đang học
 *
 * @author QuynhDNHE194681
 */
@WebServlet(urlPatterns = {
        "/teacher/classes",
        "/teacher/class/detail",
        "/teacher/class/students",
        "/teacher/class/students/import",
        "/teacher/class/student/detail",
        "/teacher/class/students/template",
        "/teacher/class/groups",
        "/expert/classes",
        "/expert/class/create",
        "/expert/class/edit",
        "/expert/class/delete",
        "/classes",
        "/class/detail"
})
@MultipartConfig(maxFileSize = 10_000_000)
public class ClassController extends HttpServlet {
    private ClassService classService;
    private StudentService studentService;
    private GroupService groupService;
    private UserDAO userDAO;
    private com.example.ams.dao.AssignmentScopeDAO assignmentScopeDAO;

    /**
     * Khởi tạo các service và DAO phụ thuộc cho ClassController.
     * 
     * @author QuynhDNHE194681
     */
    @Override
    public void init() throws ServletException {
        this.classService = new ClassService();
        this.studentService = new StudentService();
        this.groupService = new GroupService();
        this.userDAO = new UserDAO();
        this.assignmentScopeDAO = new com.example.ams.dao.AssignmentScopeDAO();
    }

    /**
     * Lấy ID người dùng hiện tại từ session.
     * 
     * @author QuynhDNHE194681
     */
    private int getCurrentUserId(HttpServletRequest request) {
        Object userIdObj = request.getSession().getAttribute("userId");
        if (userIdObj instanceof Integer) {
            return (Integer) userIdObj;
        }
        Object userObj = request.getSession().getAttribute("user");
        if (userObj instanceof com.example.ams.dto.SessionUserDTO safeUser) {
            return safeUser.getId();
        } else if (userObj instanceof User u && u.getId() != null) {
            return u.getId();
        }
        return -1;
    }

    /**
     * Lấy ID giảng viên từ thông tin người dùng trong session.
     * 
     * @author QuynhDNHE194681
     */
    private int getTeacherId(HttpServletRequest request) {
        return getCurrentUserId(request);
    }

    /**
     * Kiểm tra người dùng hiện tại có vai trò EXPERT hay không.
     * 
     * @author QuynhDNHE194681
     */
    private boolean isExpert(HttpServletRequest request) {
        String role = (String) request.getSession().getAttribute("userRole");
        return "EXPERT".equalsIgnoreCase(role);
    }

    /**
     * Kiểm tra xem người dùng có quyền tạo / sửa / phân môn cho lớp hay không (chỉ Expert quản lý).
     * 
     * @author QuynhDNHE194681
     */
    private boolean canManageClasses(HttpServletRequest request) {
        return isExpert(request);
    }

    /**
     * Điều hướng và xử lý các yêu cầu GET cho Class và Student Management.
     * 
     * @author QuynhDNHE194681
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String servletPath = request.getServletPath();
        int userId = getCurrentUserId(request);

        if ("/expert/class/create".equals(servletPath) || "/expert/class/edit".equals(servletPath)) {
            handleClassForm(request, response);
        } else if ("/teacher/class/students/import".equals(servletPath)) {
            handleStudentsImportPage(request, response, userId);
        } else if ("/teacher/class/detail".equals(servletPath) || "/class/detail".equals(servletPath)) {
            handleDetail(request, response, userId);
        } else if ("/teacher/class/students".equals(servletPath)) {
            handleStudentsPage(request, response, userId);
        } else if ("/teacher/class/student/detail".equals(servletPath)) {
            handleStudentDetailPage(request, response, userId);
        } else if ("/teacher/class/students/template".equals(servletPath)) {
            handleDownloadTemplate(request, response);
        } else if ("/teacher/class/groups".equals(servletPath)) {
            String cid = request.getParameter("classId");
            response.sendRedirect(request.getContextPath() + "/groups?classId=" + (cid != null ? cid : ""));
        } else {
            handleList(request, response, userId);
        }
    }

    /**
     * Điều hướng và xử lý các yêu cầu POST liên quan đến tạo/sửa/xóa lớp và quản lý sinh viên.
     * 
     * @author QuynhDNHE194681
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String servletPath = request.getServletPath();
        int userId = getCurrentUserId(request);

        // Class creation: ONLY Expert can create classes
        if ("/expert/class/create".equals(servletPath)) {
            if (!isExpert(request)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only Expert can create classes.");
                return;
            }
            handleClassCreate(request, response);
        } else if ("/expert/class/edit".equals(servletPath)) {
            if (!isExpert(request)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only Expert can edit classes.");
                return;
            }
            handleClassEdit(request, response);
        } else if ("/expert/class/delete".equals(servletPath)) {
            if (!isExpert(request)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Only Expert can delete classes.");
                return;
            }
            handleClassDelete(request, response);
        } else if ("/teacher/class/students/import".equals(servletPath)) {
            handleStudentsImportAction(request, response);
        }
        // Teacher actions (CRUD students / enrollment in assigned class)
        else if ("/teacher/class/students".equals(servletPath)) {
            handleStudentsAction(request, response);
        } else if ("/teacher/class/student/detail".equals(servletPath)) {
            handleUpdateStudentEnrollment(request, response, userId);
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Action not allowed.");
        }
    }

    /**
     * Hiển thị danh sách lớp học theo vai trò (Teacher, Expert, Student) kèm các bộ lọc.
     * 
     * @author QuynhDNHE194681
     */
    private void handleList(HttpServletRequest request, HttpServletResponse response, int teacherId)
            throws ServletException, IOException {
        String role = (String) request.getSession().getAttribute("userRole");
        if (role == null) role = "";

        if ("ADMIN".equalsIgnoreCase(role)) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=access-denied");
            return;
        }

        String keyword = request.getParameter("keyword");
        String status = request.getParameter("status");

        String semesterIdStr = request.getParameter("semesterId");
        Integer semesterIdFilter = null;
        try { if (semesterIdStr != null && !semesterIdStr.isBlank()) semesterIdFilter = Integer.parseInt(semesterIdStr.trim()); } catch (Exception ignored) {}

        List<ClassEntity> classes;
        List<ClassEntity> allClasses;

        boolean hasFilter = (keyword != null && !keyword.trim().isEmpty())
                || (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status.trim()))
                || semesterIdFilter != null;

        if ("EXPERT".equalsIgnoreCase(role)) {
            // Expert: Chỉ quản lý & xem các lớp học thuộc các môn mình phụ trách trong subject_experts
            String subjectIdStr = request.getParameter("subjectId");
            String teacherIdStr = request.getParameter("teacherId");
            Integer subjectId = null;
            Integer teacherIdFilter = null;
            try { if (subjectIdStr != null && !subjectIdStr.isBlank()) subjectId = Integer.parseInt(subjectIdStr.trim()); } catch (Exception ignored) {}
            try { if (teacherIdStr != null && !teacherIdStr.isBlank()) teacherIdFilter = Integer.parseInt(teacherIdStr.trim()); } catch (Exception ignored) {}

            boolean expertHasFilter = hasFilter || subjectId != null || teacherIdFilter != null;
            if (expertHasFilter) {
                // Có filter: 1 query filtered + 1 query all (để tính stats tổng)
                classes = classService.findClassesByExpertWithFilter(teacherId, keyword, status, subjectId, teacherIdFilter, semesterIdFilter);
                allClasses = classService.findClassesByExpert(teacherId);
            } else {
                // Không có filter: dùng lại cùng 1 kết quả, chỉ 1 DB round-trip
                allClasses = classService.findClassesByExpert(teacherId);
                classes = allClasses;
            }

            List<Subject> expertSubjects = classService.findActiveSubjectsByExpert(teacherId);
            try { request.setAttribute("teachers", userDAO.findActiveByRole("TEACHER")); } catch (Exception ignored) {}
            request.setAttribute("allSubjects", expertSubjects);
            request.setAttribute("subjects", expertSubjects);
            request.setAttribute("filterSubjectId", subjectId);
            request.setAttribute("filterTeacherId", teacherIdFilter);
        } else if ("STUDENT".equalsIgnoreCase(role)) {
            // Student chỉ xem các lớp mình đang theo học (Read-only)
            if (hasFilter) {
                classes = classService.findClassesByStudentWithFilter(teacherId, keyword, status, semesterIdFilter);
                allClasses = classService.findClassesByStudent(teacherId);
            } else {
                allClasses = classService.findClassesByStudent(teacherId);
                classes = allClasses;
            }
        } else {
            // Teacher chỉ xem các lớp mình được phân công trong class_subjects (Read-only với lớp)
            if (hasFilter) {
                classes = classService.findClassesByTeacherWithFilter(teacherId, keyword, status, semesterIdFilter);
                allClasses = classService.findClassesByTeacher(teacherId);
            } else {
                allClasses = classService.findClassesByTeacher(teacherId);
                classes = allClasses;
            }
        }

        try { request.setAttribute("allSemesters", classService.findAllSemesters()); } catch (Exception ignored) {}
        try { request.setAttribute("semesters", classService.findActiveSemesters()); } catch (Exception ignored) {}
        request.setAttribute("filterSemesterId", semesterIdFilter);

        int totalClasses = allClasses.size();
        int activeCount = 0;
        int plannedCount = 0;
        int completedCount = 0;
        int totalStudents = 0;

        for (ClassEntity c : allClasses) {
            String st = c.getStatus() != null ? c.getStatus().trim().toUpperCase() : "";
            if ("ACTIVE".equals(st)) {
                activeCount++;
            } else if ("PLANNED".equals(st) || "CREATED".equals(st)) {
                plannedCount++;
            } else if ("COMPLETED".equals(st) || "CLOSED".equals(st) || "ARCHIVED".equals(st)) {
                completedCount++;
            }
            totalStudents += c.getStudentCount();
        }

        request.setAttribute("classes", classes);
        request.setAttribute("totalClasses", totalClasses);
        request.setAttribute("activeClasses", activeCount);
        request.setAttribute("plannedClasses", plannedCount);
        request.setAttribute("completedClasses", completedCount);
        request.setAttribute("createdClasses", plannedCount);
        request.setAttribute("closedClasses", completedCount);
        request.setAttribute("totalStudents", totalStudents);
        request.setAttribute("keyword", keyword);
        request.setAttribute("status", status);

        // Flash message handling
        Object fSuccess = request.getSession().getAttribute("flashSuccess");
        if (fSuccess != null) {
            request.setAttribute("flashSuccess", fSuccess);
            request.getSession().removeAttribute("flashSuccess");
        }
        Object fError = request.getSession().getAttribute("flashError");
        if (fError != null) {
            request.setAttribute("flashError", fError);
            request.getSession().removeAttribute("flashError");
        }

        request.getRequestDispatcher("/WEB-INF/views/class/list.jsp").forward(request, response);
    }

    /**
     * Hiển thị chi tiết lớp học bao gồm danh sách sinh viên và nhóm trong lớp.
     * 
     * @author QuynhDNHE194681
     */
    private void handleDetail(HttpServletRequest request, HttpServletResponse response, int teacherId)
            throws ServletException, IOException {
        String role = (String) request.getSession().getAttribute("userRole");
        if (role == null) role = "";

        if ("ADMIN".equalsIgnoreCase(role)) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard?error=access-denied");
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + (canManageClasses(request) ? "/classes" : "/teacher/classes"));
            return;
        }

        try {
            int classId = Integer.parseInt(idParam);
            ClassEntity classItem = classService.getClassDetail(classId);
            if (classItem == null) {
                response.sendRedirect(request.getContextPath() + (canManageClasses(request) ? "/classes" : "/teacher/classes"));
                return;
            }

            if ("STUDENT".equalsIgnoreCase(role)) {
                response.sendRedirect(request.getContextPath() + "/student/class/detail?id=" + classId);
                return;
            }

            // Kiểm tra quyền truy cập:
            // - Expert: Chỉ xem các lớp thuộc môn mình phụ trách trong subject_experts
            // - Teacher: Chỉ xem các lớp mà mình được phân công trong class_subjects
            boolean hasPermission = false;
            if (isExpert(request)) {
                hasPermission = classService.isExpertAssignedToClass(classId, teacherId);
            } else if ("TEACHER".equalsIgnoreCase(role) && classService.isTeacherAssignedToClass(classId, teacherId)) {
                hasPermission = true;
            }

            if (!hasPermission) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to access this class.");
                return;
            }

            request.setAttribute("classItem", classItem);

            // Nếu là Expert: truyền thêm options để sửa/phân công môn và giảng viên
            if (canManageClasses(request)) {
                try { request.setAttribute("teachers", userDAO.findActiveByRole("TEACHER")); } catch (Exception ignored) {}
                try { request.setAttribute("subjects", classService.findActiveSubjectsByExpert(teacherId)); } catch (Exception ignored) {}
                try { request.setAttribute("semesters", classService.findActiveSemesters()); } catch (Exception ignored) {}
                try { request.setAttribute("allSemesters", classService.findAllSemesters()); } catch (Exception ignored) {}
            }

            // Load danh sách sinh viên và nhóm cho Teacher & Expert
            if ("TEACHER".equalsIgnoreCase(role) || canManageClasses(request)) {
                request.setAttribute("canAddRemoveStudents", isExpert(request));
                request.setAttribute("canEditStudents", isExpert(request));
                request.setAttribute("canManageGroups", "TEACHER".equalsIgnoreCase(role) && classService.isTeacherAssignedToClass(classId, teacherId));

                try {
                    List<com.example.ams.dto.ClassStudentDTO> students = studentService.listClassStudents(classId, null);
                    request.setAttribute("students", students);
                } catch (Exception ignored) {}

                try {
                    List<Group> groups = groupService.listGroups(classId);
                    request.setAttribute("groups", groups);
                    request.setAttribute("startedWorkGroupIds", groupService.getGroupIdsWithStartedWork(classId));
                    request.setAttribute("groupAssignmentNameMap", assignmentScopeDAO.getGroupAssignmentNameMap(classId));
                } catch (Exception ignored) {}
            }

            // Flash message handling
            Object fSuccess = request.getSession().getAttribute("flashSuccess");
            if (fSuccess != null) {
                request.setAttribute("flashSuccess", fSuccess);
                request.getSession().removeAttribute("flashSuccess");
            }
            Object fError = request.getSession().getAttribute("flashError");
            if (fError != null) {
                request.setAttribute("flashError", fError);
                request.getSession().removeAttribute("flashError");
            }

            request.getRequestDispatcher("/WEB-INF/views/class/detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
        }
    }

    // ---- Full Page: Create / Edit Class Form (GET) ----
    /**
     * Hiển thị giao diện form tạo mới hoặc chỉnh sửa thông tin lớp học (dành cho Expert).
     * 
     * @author QuynhDNHE194681
     */
    private void handleClassForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isExpert(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard?error=access-denied");
            return;
        }

        String servletPath = request.getServletPath();
        boolean isEdit = "/expert/class/edit".equals(servletPath);

        if (isEdit) {
            String idParam = request.getParameter("id");
            if (idParam == null || idParam.isBlank()) {
                idParam = request.getParameter("classId");
            }
            if (idParam == null || idParam.isBlank()) {
                response.sendRedirect(request.getContextPath() + "/classes");
                return;
            }
            try {
                int classId = Integer.parseInt(idParam.trim());
                int expertId = getCurrentUserId(request);
                if (!classService.isExpertAssignedToClass(classId, expertId)) {
                    request.getSession().setAttribute("flashError", "You do not have permission to edit this class (it does not belong to your assigned subjects).");
                    response.sendRedirect(request.getContextPath() + "/classes");
                    return;
                }
                ClassEntity classItem = classService.getClassDetail(classId);
                if (classItem == null) {
                    request.getSession().setAttribute("flashError", "Class not found.");
                    response.sendRedirect(request.getContextPath() + "/classes");
                    return;
                }
                request.setAttribute("classItem", classItem);
                request.setAttribute("isEdit", true);
            } catch (NumberFormatException e) {
                response.sendRedirect(request.getContextPath() + "/classes");
                return;
            }
        } else {
            request.setAttribute("isEdit", false);
        }

        int currentExpertId = getCurrentUserId(request);
        List<Subject> expertSubjects = classService.findActiveSubjectsByExpert(currentExpertId);
        try { request.setAttribute("teachers", userDAO.findActiveByRole("TEACHER")); } catch (Exception ignored) {}
        request.setAttribute("subjects", expertSubjects);
        request.setAttribute("allSubjects", expertSubjects);
        try { request.setAttribute("semesters", classService.findActiveSemesters()); } catch (Exception ignored) {}
        try { request.setAttribute("allSemesters", classService.findAllSemesters()); } catch (Exception ignored) {}

        Object fSuccess = request.getSession().getAttribute("flashSuccess");
        if (fSuccess != null) {
            request.setAttribute("flashSuccess", fSuccess);
            request.getSession().removeAttribute("flashSuccess");
        }
        Object fError = request.getSession().getAttribute("flashError");
        if (fError != null) {
            request.setAttribute("flashError", fError);
            request.getSession().removeAttribute("flashError");
        }

        request.getRequestDispatcher("/WEB-INF/views/class/class-form.jsp").forward(request, response);
    }

    // ---- Full Page: Student Import from Excel / CSV (GET) ----
    /**
     * Hiển thị giao diện import sinh viên vào lớp học từ file Excel hoặc CSV.
     * 
     * @author QuynhDNHE194681
     */
    private void handleStudentsImportPage(HttpServletRequest request, HttpServletResponse response, int teacherId)
            throws ServletException, IOException {
        String idParam = request.getParameter("classId");
        if (idParam == null || idParam.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
            return;
        }
        try {
            int classId = Integer.parseInt(idParam.trim());
            ClassEntity classItem = classService.getClassDetail(classId);
            if (classItem == null) {
                response.sendRedirect(request.getContextPath() + "/teacher/classes");
                return;
            }

            String role = (String) request.getSession().getAttribute("userRole");
            boolean hasPermission = canManageClasses(request) ||
                    ("TEACHER".equalsIgnoreCase(role) && classService.isTeacherAssignedToClass(classId, teacherId));

            if (!hasPermission) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to access students in this class.");
                return;
            }

            request.setAttribute("classItem", classItem);
            request.setAttribute("canImport", isExpert(request));

            Object fSuccess = request.getSession().getAttribute("flashSuccess");
            if (fSuccess != null) {
                request.setAttribute("flashSuccess", fSuccess);
                request.getSession().removeAttribute("flashSuccess");
            }
            Object fError = request.getSession().getAttribute("flashError");
            if (fError != null) {
                request.setAttribute("flashError", fError);
                request.getSession().removeAttribute("flashError");
            }
            Object fImportErrors = request.getSession().getAttribute("flashImportErrors");
            if (fImportErrors != null) {
                request.setAttribute("flashImportErrors", fImportErrors);
                request.getSession().removeAttribute("flashImportErrors");
            }

            request.getRequestDispatcher("/WEB-INF/views/class/student-import.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
        }
    }

    // ---- Student Import Action (POST) ----
    /**
     * Xử lý file tải lên để import danh sách sinh viên vào lớp học.
     * 
     * @author QuynhDNHE194681
     */
    private void handleStudentsImportAction(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String idParam = request.getParameter("classId");
        int teacherId = getTeacherId(request);
        int classId = 0;
        try { classId = Integer.parseInt(idParam); } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
            return;
        }

        String role = (String) request.getSession().getAttribute("userRole");
        boolean canManage = canManageClasses(request);
        boolean isAssignedTeacher = "TEACHER".equalsIgnoreCase(role)
                && classService.isTeacherAssignedToClass(classId, teacherId);

        if (!canManage && !isAssignedTeacher) {
            request.getSession().setAttribute("flashError", "You do not have permission to manage students in this class.");
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
            return;
        }

        if (!isExpert(request)) {
            request.getSession().setAttribute("flashError", "Only Expert can import students into a class.");
            response.sendRedirect(request.getContextPath() + "/teacher/class/students/import?classId=" + classId);
            return;
        }

        try {
            Part filePart = request.getPart("file");
            if (filePart != null && filePart.getSize() > 0) {
                // Validate file type: chỉ chấp nhận .xlsx, .xls, .csv
                String submittedFileName = filePart.getSubmittedFileName();
                if (submittedFileName == null || submittedFileName.trim().isEmpty()) {
                    request.getSession().setAttribute("flashError", "No file submitted. Please select a valid Excel (.xlsx, .xls) or CSV file.");
                    response.sendRedirect(request.getContextPath() + "/teacher/class/students/import?classId=" + classId);
                    return;
                }
                String lowerName = submittedFileName.trim().toLowerCase();
                if (!lowerName.endsWith(".xlsx") && !lowerName.endsWith(".xls") && !lowerName.endsWith(".csv")) {
                    request.getSession().setAttribute("flashError",
                        "Invalid file type: '" + submittedFileName + "'. Only Excel (.xlsx, .xls) or CSV (.csv) files are accepted.");
                    response.sendRedirect(request.getContextPath() + "/teacher/class/students/import?classId=" + classId);
                    return;
                }
                // Validate MIME type as secondary check
                String contentType = filePart.getContentType();
                boolean validMime = contentType == null
                    || contentType.contains("spreadsheet")
                    || contentType.contains("excel")
                    || contentType.contains("csv")
                    || contentType.contains("text/plain")
                    || contentType.contains("text/csv")
                    || contentType.contains("application/vnd.ms-excel")
                    || contentType.contains("application/octet-stream");
                if (!validMime) {
                    request.getSession().setAttribute("flashError",
                        "Invalid file format. Only Excel (.xlsx, .xls) or CSV (.csv) files are accepted.");
                    response.sendRedirect(request.getContextPath() + "/teacher/class/students/import?classId=" + classId);
                    return;
                }
                ImportResultDTO result = studentService.importFromExcel(classId, filePart.getInputStream());
                if (result.successCount() > 0) {
                    request.getSession().setAttribute("flashSuccess",
                            "Successfully imported " + result.successCount() + " student(s) into the class.");
                }
                if (!result.failedRows().isEmpty()) {
                    request.getSession().setAttribute("flashImportErrors", result.failedRows());
                    if (result.successCount() == 0) {
                        request.getSession().setAttribute("flashError",
                                "No students were added. " + result.failedRows().size() + " account(s) encountered errors detailed below.");
                    } else {
                        request.getSession().setAttribute("flashError",
                                result.failedRows().size() + " account(s) could not be added to the class. Please see detailed reasons below.");
                    }
                    response.sendRedirect(request.getContextPath() + "/teacher/class/students/import?classId=" + classId);
                    return;
                } else {
                    response.sendRedirect(request.getContextPath() + "/teacher/class/students?classId=" + classId);
                    return;
                }
            } else {
                request.getSession().setAttribute("flashError", "Please select a valid Excel (.xlsx, .xls) or CSV file.");
            }
        } catch (IllegalArgumentException ex) {
            request.getSession().setAttribute("flashError", ex.getMessage());
        } catch (Exception ex) {
            request.getSession().setAttribute("flashError", "Error: " + ex.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/teacher/class/students/import?classId=" + classId);
    }

    // ---- Student Management Page (GET) ----
    /**
     * Hiển thị trang quản lý sinh viên trong lớp học kèm tìm kiếm và phân quyền thao tác.
     * 
     * @author QuynhDNHE194681
     */
    private void handleStudentsPage(HttpServletRequest request, HttpServletResponse response, int teacherId)
            throws ServletException, IOException {
        String idParam = request.getParameter("classId");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
            return;
        }
        try {
            int classId = Integer.parseInt(idParam);
            ClassEntity classItem = classService.getClassDetail(classId);
            if (classItem == null) {
                response.sendRedirect(request.getContextPath() + "/teacher/classes");
                return;
            }

            String role = (String) request.getSession().getAttribute("userRole");
            // Teacher quản lý SV trong lớp phụ trách; Expert có quyền xem/quản lý
            boolean hasPermission = canManageClasses(request) ||
                    ("TEACHER".equalsIgnoreCase(role) && classService.isTeacherAssignedToClass(classId, teacherId));

            if (!hasPermission) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to access students in this class.");
                return;
            }

            request.setAttribute("classItem", classItem);

            String keyword = request.getParameter("keyword");
            request.setAttribute("keyword", keyword);

            // Chỉ Expert mới được thêm, xóa, sửa, import SV (Expert)
            request.setAttribute("canAddRemoveStudents", isExpert(request));
            request.setAttribute("canEditStudents", isExpert(request));

            try {
                List<com.example.ams.dto.ClassStudentDTO> students = studentService.listClassStudents(classId, keyword);
                request.setAttribute("students", students);
            } catch (Exception ex) {
                request.setAttribute("flashError", "Failed to load students: " + ex.getMessage());
            }

            Object fSuccess = request.getSession().getAttribute("flashSuccess");
            if (fSuccess != null) {
                request.setAttribute("flashSuccess", fSuccess);
                request.getSession().removeAttribute("flashSuccess");
            }
            Object fError = request.getSession().getAttribute("flashError");
            if (fError != null) {
                request.setAttribute("flashError", fError);
                request.getSession().removeAttribute("flashError");
            }
            Object fImportErrors = request.getSession().getAttribute("flashImportErrors");
            if (fImportErrors != null) {
                request.setAttribute("flashImportErrors", fImportErrors);
                request.getSession().removeAttribute("flashImportErrors");
            }

            request.getRequestDispatcher("/WEB-INF/views/class/students.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
        }
    }

    // ---- Student Detail Page (GET) ----
    /**
     * Hiển thị chi tiết thông tin và trạng thái tham gia lớp học của sinh viên.
     * 
     * @author QuynhDNHE194681
     */
    private void handleStudentDetailPage(HttpServletRequest request, HttpServletResponse response, int teacherId)
            throws ServletException, IOException {
        String classIdParam = request.getParameter("classId");
        String studentIdParam = request.getParameter("studentId");

        if (classIdParam == null || studentIdParam == null) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
            return;
        }

        try {
            int classId = Integer.parseInt(classIdParam);
            int studentId = Integer.parseInt(studentIdParam);

            ClassEntity classItem = classService.getClassDetail(classId);
            if (classItem == null) {
                response.sendRedirect(request.getContextPath() + "/teacher/classes");
                return;
            }

            String role = (String) request.getSession().getAttribute("userRole");
            boolean hasPermission = canManageClasses(request) ||
                    ("TEACHER".equalsIgnoreCase(role) && classService.isTeacherAssignedToClass(classId, teacherId));

            if (!hasPermission) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to view student details.");
                return;
            }

            com.example.ams.dto.ClassStudentDTO studentDetail = studentService.getClassStudentDetail(classId, studentId);
            if (studentDetail == null) {
                request.getSession().setAttribute("flashError", "Student enrollment not found in this class.");
                response.sendRedirect(request.getContextPath() + "/teacher/class/students?classId=" + classId);
                return;
            }

            request.setAttribute("classItem", classItem);
            request.setAttribute("studentDetail", studentDetail);
            request.setAttribute("canEditStudent", isExpert(request));

            // Lấy danh sách nhóm của sinh viên này trong lớp, phân theo assignment
            request.setAttribute("studentGroupsByAssignment",
                    groupService.getGroupsOfStudentInClass(classId, studentId));

            Object fSuccess = request.getSession().getAttribute("flashSuccess");
            if (fSuccess != null) {
                request.setAttribute("flashSuccess", fSuccess);
                request.getSession().removeAttribute("flashSuccess");
            }
            Object fError = request.getSession().getAttribute("flashError");
            if (fError != null) {
                request.setAttribute("flashError", fError);
                request.getSession().removeAttribute("flashError");
            }

            request.getRequestDispatcher("/WEB-INF/views/class/student-detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Error: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
        }
    }

    // ---- Update Student Enrollment Status + Note (POST) ----
    /**
     * Cập nhật trạng thái tham gia lớp học (ACTIVE/INACTIVE) và ghi chú của sinh viên.
     * 
     * @author QuynhDNHE194681
     */
    private void handleUpdateStudentEnrollment(HttpServletRequest request, HttpServletResponse response, int teacherId)
            throws IOException {
        String classIdParam = request.getParameter("classId");
        String studentIdParam = request.getParameter("studentId");
        String status = request.getParameter("status");
        String note = request.getParameter("note");

        if (classIdParam == null || studentIdParam == null || status == null) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
            return;
        }

        String cleanStatus = status.trim().toUpperCase();
        if (!"ACTIVE".equals(cleanStatus) && !"INACTIVE".equals(cleanStatus)) {
            cleanStatus = "ACTIVE";
        }

        try {
            int classId = Integer.parseInt(classIdParam);
            int studentId = Integer.parseInt(studentIdParam);

            if (!isExpert(request)) {
                request.getSession().setAttribute("flashError", "Teacher cannot edit student enrollment. Only Expert can edit student information.");
                response.sendRedirect(request.getContextPath() + "/teacher/class/students?classId=" + classIdParam);
                return;
            }

            com.example.ams.dto.ClassStudentDTO detail = studentService.getClassStudentDetail(classId, studentId);
            if (detail != null) {
                studentService.updateEnrollmentStatus(classId, studentId, cleanStatus);
                if (note != null) {
                    studentService.updateEnrollmentNote(classId, studentId, note.trim());
                }
                request.getSession().setAttribute("flashSuccess", "Student information updated successfully.");
            } else {
                request.getSession().setAttribute("flashError", "Enrollment not found.");
            }

            response.sendRedirect(request.getContextPath() + "/teacher/class/student/detail?classId=" + classId + "&studentId=" + studentId);
        } catch (Exception ex) {
            request.getSession().setAttribute("flashError", "Failed to update: " + ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/teacher/class/students?classId=" + classIdParam);
        }
    }

    // ---- Download Excel Import Template ----
    /**
     * Tải xuống file CSV mẫu để import danh sách sinh viên vào lớp.
     * 
     * @author QuynhDNHE194681
     */
    private void handleDownloadTemplate(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"students_import_template.csv\"");
        response.getWriter().write("\uFEFFusername,fullName,email\nSE123456,Nguyen Van A,se123456@gmail.com\nSE123457,Tran Thi B,se123457@gmail.com\nSE123458,Le Van C,\n");
    }

    // ---- Student Actions (POST: add / remove / import / toggleStatus) ----
    /**
     * Xử lý các thao tác quản lý sinh viên trong lớp: thêm mới sinh viên, đổi trạng thái (toggle/updateStatus), xóa sinh viên.
     * 
     * @author QuynhDNHE194681
     */
    private void handleStudentsAction(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        String idParam = request.getParameter("classId");
        String action = request.getParameter("action");
        int teacherId = getTeacherId(request);
        int classId = 0;
        try { classId = Integer.parseInt(idParam); } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
            return;
        }

        String role = (String) request.getSession().getAttribute("userRole");
        boolean canManage = canManageClasses(request); // Expert
        boolean isAssignedTeacher = "TEACHER".equalsIgnoreCase(role)
                && classService.isTeacherAssignedToClass(classId, teacherId);

        // Teacher chỉ được phép vào trang này nếu được phân công; Expert thì luôn vào được
        boolean hasAccess = canManage || isAssignedTeacher;
        if (!hasAccess) {
            request.getSession().setAttribute("flashError", "You do not have permission to manage students in this class.");
            response.sendRedirect(request.getContextPath() + "/teacher/classes");
            return;
        }

        // Chỉ Expert mới được thêm, xóa, import sinh viên (Expert)
        boolean canAddRemove = isExpert(request);

        String redirectUrl = request.getContextPath() + "/teacher/class/students?classId=" + classId;
        String customReturn = request.getParameter("returnUrl");
        if (customReturn != null && !customReturn.trim().isEmpty()) {
            redirectUrl = customReturn.trim();
        }

        try {
            if ("add".equals(action)) {
                if (!canAddRemove) {
                    request.getSession().setAttribute("flashError", "Only Expert can add students to a class.");
                    response.sendRedirect(redirectUrl);
                    return;
                }
                String username = request.getParameter("username");

                if (username == null || username.trim().isEmpty()) {
                    request.getSession().setAttribute("flashError", "Student Username / Student ID is required.");
                } else {
                    String cleanUsername = username.trim();

                    // Find student by username
                    User existing = userDAO.findByUsernameOrEmail(cleanUsername);

                    if (existing != null) {
                        if (!"STUDENT".equalsIgnoreCase(existing.getRole())) {
                            request.getSession().setAttribute("flashError",
                                "Account '" + cleanUsername + "' has role " + existing.getRole()
                                + " (only accounts with STUDENT role can be enrolled in classes).");
                        } else {
                            studentService.enrollStudent(new StudentFormDTO(classId, existing.getId(), "ACTIVE"));
                            request.getSession().setAttribute("flashSuccess",
                                "Student '" + existing.getUsername() + "' enrolled successfully.");
                        }
                    } else {
                        // Account does not exist in AMS -> báo lỗi, không tự tạo tài khoản mới
                        request.getSession().setAttribute("flashError",
                            "Student '" + cleanUsername + "' does not exist in the AMS system. "
                            + "Please have the student register first or contact Administrator to create an account.");
                    }
                }
            } else if ("toggleStatus".equals(action) || "updateStatus".equals(action)) {
                // Chỉ Expert mới được phép cập nhật trạng thái SV (Teacher chỉ xem)
                if (!canAddRemove) {
                    request.getSession().setAttribute("flashError", "Teacher cannot change student status. Only Expert can manage student enrollment status.");
                    response.sendRedirect(redirectUrl);
                    return;
                }
                String stuIdParam = request.getParameter("studentId");
                String targetStatus = request.getParameter("targetStatus");
                if (stuIdParam != null && !stuIdParam.isEmpty()) {
                    int studentId = Integer.parseInt(stuIdParam);
                    com.example.ams.dao.StudentDAO dao = new com.example.ams.dao.StudentDAO();
                    com.example.ams.entity.ClassStudent cs = dao.findByClassAndStudent(classId, studentId);
                    if (cs != null) {
                        String newStatus = "ACTIVE".equalsIgnoreCase(targetStatus) ? "ACTIVE" : "INACTIVE";
                        studentService.updateEnrollmentStatus(classId, studentId, newStatus);
                        request.getSession().setAttribute("flashSuccess", "Student status successfully updated to " + newStatus + ".");
                    } else {
                        request.getSession().setAttribute("flashError", "Student not found in this class.");
                    }
                }
            } else if ("remove".equals(action)) {
                if (!canAddRemove) {
                    request.getSession().setAttribute("flashError", "Only Expert can remove students from a class.");
                    response.sendRedirect(redirectUrl);
                    return;
                }
                String stuIdParam = request.getParameter("studentId");
                if (stuIdParam != null && !stuIdParam.isEmpty()) {
                    int studentId = Integer.parseInt(stuIdParam);
                    try {
                        studentService.removeStudent(classId, studentId);
                        request.getSession().setAttribute("flashSuccess", "Student removed from class.");
                    } catch (Exception ex) {
                        studentService.updateEnrollmentStatus(classId, studentId, "INACTIVE");
                        request.getSession().setAttribute("flashSuccess", "Student has linked coursework/records in this class, so status was updated to INACTIVE.");
                    }
                }
            } else if ("import".equals(action)) {
                if (!canAddRemove) {
                    request.getSession().setAttribute("flashError", "Only Expert can import students into a class.");
                    response.sendRedirect(redirectUrl);
                    return;
                }
                Part filePart = request.getPart("file");
                if (filePart != null && filePart.getSize() > 0) {
                    ImportResultDTO result = studentService.importFromExcel(classId, filePart.getInputStream());
                    if (result.successCount() > 0) {
                        request.getSession().setAttribute("flashSuccess",
                                "Successfully imported " + result.successCount() + " student(s) into the class.");
                    }
                    if (!result.failedRows().isEmpty()) {
                        request.getSession().setAttribute("flashImportErrors", result.failedRows());
                        if (result.successCount() == 0) {
                            request.getSession().setAttribute("flashError",
                                    "No students were added. See errors below.");
                        } else {
                            request.getSession().setAttribute("flashError",
                                    "Import completed with " + result.failedRows().size() + " error(s). See details below.");
                        }
                    }
                } else {
                    request.getSession().setAttribute("flashError", "Please select a valid Excel (.xlsx, .xls) or CSV file.");
                }
            }
        } catch (IllegalArgumentException ex) {
            request.getSession().setAttribute("flashError", ex.getMessage());
        } catch (Exception ex) {
            request.getSession().setAttribute("flashError", "Error: " + ex.getMessage());
        }

        response.sendRedirect(redirectUrl);
    }
    // ---- Class Actions for Expert (Create / Edit / Delete) ----
    /**
     * Xử lý tạo mới lớp học kèm phân công môn học và giảng viên (dành riêng cho Expert).
     * 
     * @author QuynhDNHE194681
     */
    private void handleClassCreate(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String classCode     = request.getParameter("classCode");
        String className     = request.getParameter("className");
        String description   = request.getParameter("description");
        String status        = request.getParameter("status");
        String semesterIdStr = request.getParameter("semesterId");

        String[] subjectIdsArr = request.getParameterValues("subjectId[]");
        if (subjectIdsArr == null || subjectIdsArr.length == 0) {
            subjectIdsArr = request.getParameterValues("subjectId");
        }
        String[] teacherIdsArr = request.getParameterValues("teacherId[]");
        if (teacherIdsArr == null || teacherIdsArr.length == 0) {
            teacherIdsArr = request.getParameterValues("teacherId");
        }

        String redirectUrl = request.getContextPath() + "/classes";

        if (isBlank(classCode) || isBlank(className) || isBlank(semesterIdStr)) {
            request.getSession().setAttribute("flashError", "Class Code, Class Name, and Semester are required.");
            response.sendRedirect(redirectUrl);
            return;
        }

        classCode = classCode.trim().toUpperCase();
        if (classService.existsClassCode(classCode)) {
            request.getSession().setAttribute("flashError", "Class Code '" + classCode + "' already exists.");
            response.sendRedirect(redirectUrl);
            return;
        }

        // Validate that at least one valid Subject and Assigned Lecturer are selected
        List<int[]> pairsToAssign = new ArrayList<>();
        if (subjectIdsArr != null && teacherIdsArr != null) {
            int len = Math.min(subjectIdsArr.length, teacherIdsArr.length);
            for (int i = 0; i < len; i++) {
                String sStr = subjectIdsArr[i];
                String tStr = teacherIdsArr[i];
                if (!isBlank(sStr) && !isBlank(tStr)) {
                    try {
                        int sId = Integer.parseInt(sStr.trim());
                        int tId = Integer.parseInt(tStr.trim());
                        if (sId > 0 && tId > 0) {
                            pairsToAssign.add(new int[]{sId, tId});
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
        }

        if (pairsToAssign.isEmpty()) {
            request.getSession().setAttribute("flashError", "At least one Subject and Assigned Lecturer must be selected for the class.");
            response.sendRedirect(redirectUrl);
            return;
        }

        try {
            ClassEntity cls = new ClassEntity();
            cls.setSemesterId(Integer.parseInt(semesterIdStr.trim()));
            cls.setClassCode(classCode);
            cls.setClassName(className.trim());
            cls.setDescription(description != null ? description.trim() : "");
            String normStatus = "PLANNED".equalsIgnoreCase(status) ? "PLANNED" : "ACTIVE";
            cls.setStatus(normStatus);

            int newClassId = classService.createClassAndReturnId(cls);
            if (newClassId > 0) {
                int assignedCount = 0;
                for (int[] pair : pairsToAssign) {
                    classService.assignSubjectAndTeacher(newClassId, pair[0], pair[1]);
                    assignedCount++;
                }
                String msg = "Class " + classCode + " created successfully with " + assignedCount + " subject(s) and assigned lecturer(s).";
                request.getSession().setAttribute("flashSuccess", msg);
            } else {
                request.getSession().setAttribute("flashError", "Failed to create class, please try again.");
            }
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("flashError", "Invalid data format.");
        }
        response.sendRedirect(redirectUrl);
    }

    /**
     * Xử lý chỉnh sửa thông tin lớp học và cập nhật phân công môn học/giảng viên (dành riêng cho Expert).
     * 
     * @author QuynhDNHE194681
     */
    private void handleClassEdit(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String classIdStr    = request.getParameter("classId");
        String className     = request.getParameter("className");
        String description   = request.getParameter("description");
        String status        = request.getParameter("status");
        String teacherIdStr  = request.getParameter("teacherId");
        String semesterIdStr = request.getParameter("semesterId");
        String subjectIdStr  = request.getParameter("subjectId");

        String returnUrl = request.getParameter("returnUrl");
        String redirectUrl = !isBlank(returnUrl) ? returnUrl : (request.getContextPath() + "/classes");

        if (isBlank(classIdStr) || isBlank(className)) {
            request.getSession().setAttribute("flashError", "Invalid data.");
            response.sendRedirect(redirectUrl);
            return;
        }

        try {
            int classId = Integer.parseInt(classIdStr.trim());
            int expertId = getCurrentUserId(request);
            if (!classService.isExpertAssignedToClass(classId, expertId)) {
                request.getSession().setAttribute("flashError", "You do not have permission to modify this class (it does not belong to your assigned subjects).");
                response.sendRedirect(redirectUrl);
                return;
            }

            ClassEntity existing = classService.getClassDetail(classId);
            if (existing == null) {
                request.getSession().setAttribute("flashError", "Class not found.");
                response.sendRedirect(redirectUrl);
                return;
            }

            ClassEntity cls = new ClassEntity();
            cls.setClassId(classId);
            if (!isBlank(semesterIdStr)) {
                cls.setSemesterId(Integer.parseInt(semesterIdStr.trim()));
            }
            if (!isBlank(teacherIdStr)) {
                cls.setTeacherId(Integer.parseInt(teacherIdStr.trim()));
            }
            if (!isBlank(subjectIdStr)) {
                cls.setSubjectId(Integer.parseInt(subjectIdStr.trim()));
            }
            cls.setClassCode(existing.getClassCode());
            cls.setClassName(className.trim());
            cls.setDescription(description != null ? description.trim() : "");
            String normStatus = "COMPLETED".equalsIgnoreCase(existing.getStatus())
                    ? "COMPLETED"
                    : ("PLANNED".equalsIgnoreCase(status) ? "PLANNED" : "ACTIVE");
            cls.setStatus(normStatus);

            if (classService.updateClass(cls)) {
                // Also assign subjects & teachers from multi-subject rows if provided
                String[] subjectIdsArr = request.getParameterValues("subjectId[]");
                if (subjectIdsArr == null || subjectIdsArr.length == 0) {
                    subjectIdsArr = request.getParameterValues("subjectId");
                }
                String[] teacherIdsArr = request.getParameterValues("teacherId[]");
                if (teacherIdsArr == null || teacherIdsArr.length == 0) {
                    teacherIdsArr = request.getParameterValues("teacherId");
                }
                if (subjectIdsArr != null && teacherIdsArr != null) {
                    int len = Math.min(subjectIdsArr.length, teacherIdsArr.length);
                    for (int i = 0; i < len; i++) {
                        String sStr = subjectIdsArr[i];
                        String tStr = teacherIdsArr[i];
                        if (!isBlank(sStr) && !isBlank(tStr)) {
                            try {
                                int sId = Integer.parseInt(sStr.trim());
                                int tId = Integer.parseInt(tStr.trim());
                                if (sId > 0 && tId > 0) {
                                    classService.assignSubjectAndTeacher(classId, sId, tId);
                                }
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                }
                request.getSession().setAttribute("flashSuccess", "Class " + existing.getClassCode() + " updated successfully.");
            } else {
                request.getSession().setAttribute("flashError", "Update failed.");
            }
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("flashError", "Invalid data format.");
        }
        response.sendRedirect(redirectUrl);
    }

    /**
     * Xử lý xóa lớp học (chỉ cho phép khi lớp chưa có sinh viên đăng ký, dành riêng cho Expert).
     * 
     * @author QuynhDNHE194681
     */
    private void handleClassDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String classIdStr = request.getParameter("classId");
        if (isBlank(classIdStr)) classIdStr = request.getParameter("id");

        String redirectUrl = request.getContextPath() + "/classes";

        if (!isBlank(classIdStr)) {
            try {
                int classId = Integer.parseInt(classIdStr.trim());
                int expertId = getCurrentUserId(request);
                if (!classService.isExpertAssignedToClass(classId, expertId)) {
                    request.getSession().setAttribute("flashError", "You do not have permission to delete this class (it does not belong to your assigned subjects).");
                    response.sendRedirect(redirectUrl);
                    return;
                }
                boolean deleted = classService.deleteClass(classId);
                if (deleted) {
                    request.getSession().setAttribute("flashSuccess", "Class deleted successfully.");
                } else {
                    ClassEntity existing = classService.getClassDetail(classId);
                    if (existing != null && existing.getStudentCount() > 0) {
                        request.getSession().setAttribute("flashError",
                            "Cannot delete class '" + existing.getClassCode() + "' because it has " + existing.getStudentCount() + " enrolled student(s). Please remove students first.");
                    } else {
                        request.getSession().setAttribute("flashError", "Failed to delete class.");
                    }
                }
            } catch (NumberFormatException e) {
                request.getSession().setAttribute("flashError", "Invalid Class ID.");
            }
        }
        response.sendRedirect(redirectUrl);
    }

    /**
     * Kiểm tra chuỗi null hoặc rỗng.
     * 
     * @author QuynhDNHE194681
     */
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
