package com.example.ams.controller;

import com.example.ams.dto.AssignmentFormDTO;
import com.example.ams.dto.SessionUserDTO;

import com.example.ams.entity.Assignment;
import com.example.ams.entity.AssignmentScope;
import com.example.ams.entity.AssignmentTemplate;
import com.example.ams.entity.ClassEntity;
import com.example.ams.entity.Group;
import com.example.ams.service.AssignmentEvaluationService;
import com.example.ams.service.ClassService;
import com.example.ams.util.AuthFormUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@WebServlet(urlPatterns = {
        "/teacher/assignments",
        "/teacher/assignment/detail",
        "/teacher/assignment/close",
        "/teacher/assignment/delete"
})
/** Điều phối danh sách, chi tiết, tạo, cập nhật và xóa bài tập của giảng viên. */
public class AssignmentController extends HttpServlet {

    private final AssignmentEvaluationService service = new AssignmentEvaluationService();
    private final ClassService classService = new ClassService();

    /** Hiển thị danh sách hoặc chi tiết bài tập theo đường dẫn được yêu cầu. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String servletPath = req.getServletPath();

        HttpSession session = req.getSession(false);
        SessionUserDTO user = (session != null) ? (SessionUserDTO) session.getAttribute("user") : null;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        try {
            if ("/teacher/assignments".equals(servletPath)) {
                String search = req.getParameter("search");
                String status = req.getParameter("status");
                List<ClassEntity> classes = distinctClasses(classService.findClassesByTeacher(user.getId()));
                List<AssignmentTemplate> templates = service.listTemplatesForTeacher(user.getId());
                Integer classId = parsePositiveInt(req.getParameter("classId"));
                Integer templateId = parsePositiveInt(req.getParameter("templateId"));
                Integer requestedTemplateId = templateId;
                Integer requestedClassId = classId;
                if (requestedClassId != null
                        && classes.stream().noneMatch(c -> c.getClassId() == requestedClassId)) {
                    classId = null;
                    req.setAttribute("filterError", "Lớp lọc không nằm trong danh sách lớp bạn được phân công.");
                }
                if (templateId != null
                        && templates.stream().noneMatch(t -> java.util.Objects.equals(t.getTemplateId(), requestedTemplateId))) {
                    templateId = null;
                    req.setAttribute("filterError", "Template lọc không khả dụng cho các lớp bạn được phân công.");
                }
                req.setAttribute("classes", classes);
                req.setAttribute("templates", templates);
                req.setAttribute("filterClassId", classId);
                req.setAttribute("filterTemplateId", templateId);
                req.setAttribute("assignments",
                        service.listAssignmentsByTeacher(user.getId(), search, status, classId, templateId));
                req.getRequestDispatcher("/WEB-INF/views/assignment/assignment-list.jsp").forward(req, resp);
            } else if ("/teacher/assignment/detail".equals(servletPath)) {
                Assignment assignment = new Assignment();
                Integer assignmentId = parsePositiveInt(req.getParameter("id"));
                if (assignmentId != null) {
                    assignment = service.getAssignmentById(assignmentId);
                    if (assignment == null || !Objects.equals(assignment.getTeacherId(), user.getId())) {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy bài tập.");
                        return;
                    }
                    req.setAttribute("assignment", assignment);
                    AuthFormUtil.csrf(session);
                    DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
                    req.setAttribute("startDateValue", assignment.getStartDate() == null ? "" : assignment.getStartDate().format(inputFormat));
                    req.setAttribute("dueDateValue", assignment.getDueDate() == null ? "" : assignment.getDueDate().format(inputFormat));
                    List<AssignmentScope> scopes = service.getAssignmentScopes(assignmentId);
                    if (scopes != null && !scopes.isEmpty()) {
                        req.setAttribute("scopeTypeValue", scopes.get(0).getScopeType());
                        req.setAttribute("targetGroupIdValue", scopes.get(0).getGroupId());
                    }
                }
                if (req.getParameter("title") != null) {
                    assignment.setTitle(req.getParameter("title"));
                }
                if (req.getParameter("description") != null) {
                    assignment.setDescription(req.getParameter("description"));
                }
                if (req.getParameter("scopeType") != null) {
                    req.setAttribute("scopeTypeValue", req.getParameter("scopeType"));
                }
                req.setAttribute("startDateValue", req.getParameter("startDate") != null
                        ? req.getParameter("startDate")
                        : assignment.getStartDate() == null ? "" : assignment.getStartDate().format(
                                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
                req.setAttribute("dueDateValue", req.getParameter("dueDate") != null
                        ? req.getParameter("dueDate")
                        : assignment.getDueDate() == null ? "" : assignment.getDueDate().format(
                                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
                Integer selectedClassId = parsePositiveInt(req.getParameter("classId"));
                if (selectedClassId == null && assignment.getClassId() != null) {
                    selectedClassId = assignment.getClassId();
                }
                List<AssignmentTemplate> formTemplates =
                        prepareAssignmentForm(req, user.getId(), assignment, selectedClassId);
                Integer selectedTemplateId = req.getParameter("templateId") != null
                        ? parsePositiveInt(req.getParameter("templateId")) : assignment.getTemplateId();
                req.setAttribute("selectedTemplateId", selectedTemplateId);
                req.setAttribute("selectedTemplateAvailable", selectedTemplateId != null
                        && formTemplates.stream().anyMatch(t -> java.util.Objects.equals(t.getTemplateId(), selectedTemplateId)));
                req.getRequestDispatcher("/WEB-INF/views/assignment/assignment-detail.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            log("Failed to load assignment page", e);
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    /** Lưu thay đổi bài tập hoặc xóa bài tập, sau đó chuyển về danh sách. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String servletPath = req.getServletPath();
        HttpSession session = req.getSession(false);
        SessionUserDTO user = session == null ? null : (SessionUserDTO) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        try {
            if ("/teacher/assignment/detail".equals(servletPath)) {
                AssignmentFormDTO dto = new AssignmentFormDTO();
                String idStr = req.getParameter("assignmentId");
                if (idStr != null && !idStr.isEmpty()) {
                    dto.setAssignmentId(Integer.parseInt(idStr));
                }
                dto.setTemplateId(parseRequiredInt(req.getParameter("templateId"), "Template"));
                dto.setTeacherId(user.getId());
                dto.setTitle(req.getParameter("title"));
                dto.setDescription(req.getParameter("description"));
                dto.setStartDate(LocalDateTime.parse(req.getParameter("startDate")));
                dto.setDueDate(LocalDateTime.parse(req.getParameter("dueDate")));
                dto.setScopeType(req.getParameter("scopeType"));
                dto.setTargetClassId(parseRequiredInt(req.getParameter("targetClassId"), "Class"));

                String groupIdStr = req.getParameter("targetGroupId");
                if (groupIdStr != null && !groupIdStr.isEmpty()) {
                    dto.setTargetGroupId(parseRequiredInt(groupIdStr, "Group"));
                }

                dto.setStatus(req.getParameter("status"));

                service.saveOrUpdateAssignment(dto);
                resp.sendRedirect(req.getContextPath() + "/teacher/assignments");
            } else if ("/teacher/assignment/close".equals(servletPath)) {
                if (!"TEACHER".equalsIgnoreCase(user.getRole())
                        || !AuthFormUtil.validCsrf(session, req.getParameter("csrfToken"))) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int assignmentId = parseRequiredInt(req.getParameter("id"), "Assignment");
                service.closeAssignment(assignmentId, user.getId());
                resp.sendRedirect(req.getContextPath() + "/teacher/assignments");
            } else if ("/teacher/assignment/delete".equals(servletPath)) {

                int assignmentId = Integer.parseInt(req.getParameter("id"));
                service.deleteAssignment(assignmentId, user.getId());
                resp.sendRedirect(req.getContextPath() + "/teacher/assignments");
            }
        } catch (Exception e) {
            log("Failed to process assignment request at " + servletPath, e);

            String msg;
            if (e instanceof NumberFormatException || e instanceof java.time.format.DateTimeParseException) {
                msg = "Dữ liệu nhập không hợp lệ, vui lòng kiểm tra lại các ô số và ngày.";
            } else if (e instanceof IllegalArgumentException && e.getMessage() != null) {
                msg = e.getMessage();
            } else {
                msg = "Đã xảy ra lỗi khi xử lý yêu cầu, vui lòng thử lại.";
            }
            req.setAttribute("error", msg);

            if ("/teacher/assignment/detail".equals(servletPath)) {
                // Quay lại form, giữ nguyên dữ liệu vừa nhập, hiện lỗi đỏ phía trên form
                Assignment a = new Assignment();
                a.setAssignmentId(parseIntOrNull(req.getParameter("assignmentId")));
                a.setTemplateId(parseIntOrNull(req.getParameter("templateId")));
                a.setClassId(parseIntOrNull(req.getParameter("targetClassId")));
                a.setTitle(req.getParameter("title"));
                a.setDescription(req.getParameter("description"));
                req.setAttribute("assignment", a);
                req.setAttribute("startDateValue", req.getParameter("startDate"));
                req.setAttribute("dueDateValue", req.getParameter("dueDate"));
                req.setAttribute("scopeTypeValue", req.getParameter("scopeType"));
                req.setAttribute("targetGroupIdValue", req.getParameter("targetGroupId"));
                req.setAttribute("selectedTemplateId", parseIntOrNull(req.getParameter("templateId")));
                Integer selectedClassId = parsePositiveInt(req.getParameter("targetClassId"));
                try {
                    List<AssignmentTemplate> formTemplates =
                            prepareAssignmentForm(req, user.getId(), a, selectedClassId);
                    Integer selectedTemplateId = parseIntOrNull(req.getParameter("templateId"));
                    req.setAttribute("selectedTemplateAvailable", selectedTemplateId != null
                            && formTemplates.stream().anyMatch(t -> java.util.Objects.equals(t.getTemplateId(), selectedTemplateId)));
                } catch (Exception prepareError) {
                    log("Failed to reload assignment form options", prepareError);
                    req.setAttribute("error", "Không thể tải lựa chọn lớp, template hoặc nhóm. Vui lòng thử lại.");
                    req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
                    return;
                }
                req.getRequestDispatcher("/WEB-INF/views/assignment/assignment-detail.jsp").forward(req, resp);
            } else if ("/teacher/assignment/delete".equals(servletPath)
                    || "/teacher/assignment/close".equals(servletPath)) {
            // Quay về danh sách, hiện dòng đỏ ngay trên trang
            resp.sendRedirect(req.getContextPath() + "/teacher/assignments?error="
                    + java.net.URLEncoder.encode(msg, java.nio.charset.StandardCharsets.UTF_8));
        } else {
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
        }
    }

    private List<AssignmentTemplate> prepareAssignmentForm(HttpServletRequest req, int teacherId,
                                                           Assignment assignment, Integer selectedClassId)
            throws Exception {
        List<ClassEntity> classes = distinctClasses(classService.findClassesByTeacher(teacherId));
        if (selectedClassId != null && classes.stream().noneMatch(c -> c.getClassId() == selectedClassId)) {
            throw new IllegalArgumentException("Lớp đã chọn không nằm trong danh sách lớp bạn được phân công.");
        }
        req.setAttribute("assignment", assignment);
        req.setAttribute("classes", classes);
        req.setAttribute("selectedClassId", selectedClassId);

        List<AssignmentTemplate> templates = List.of();
        List<Group> groups = List.of();
        if (selectedClassId != null) {
            templates = service.listTemplatesForClass(selectedClassId, teacherId);
            groups = service.listActiveGroupsForClass(selectedClassId);
        }
        req.setAttribute("templates", templates);
        req.setAttribute("groups", groups);
        return templates;
    }

    private List<ClassEntity> distinctClasses(List<ClassEntity> classes) {
        Set<Integer> seen = new HashSet<>();
        return classes.stream().filter(cls -> seen.add(cls.getClassId())).toList();
    }

    private Integer parsePositiveInt(String value) {
        try {
            if (value == null || value.isBlank()) return null;
            int parsed = Integer.parseInt(value.trim());
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseRequiredInt(String value, String field) {
        Integer parsed = parsePositiveInt(value);
        if (parsed == null) {
            throw new IllegalArgumentException("Hãy chọn giá trị hợp lệ cho " + field + ".");
        }
        return parsed;
    }

    private Integer parseIntOrNull(String s) {
        try {
            return (s == null || s.trim().isEmpty()) ? null : Integer.valueOf(s.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
