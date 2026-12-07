package com.example.ams.controller;

import com.example.ams.dto.SessionUserDTO;
import com.example.ams.dto.TeacherScopeForm;
import com.example.ams.service.TeacherScopeService;
import com.example.ams.util.AuthFormUtil;
import com.example.ams.util.StudentWorkflowValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet(urlPatterns = { "/teacher/assignment/scopes", "/teacher/assignment/scope", "/teacher/assignment/tasks" })
public class TeacherScopeController extends HttpServlet {

    private final TeacherScopeService service = new TeacherScopeService();

    /** HuyLQ update: Hien thi scope va task theo assignment duoc chon tu danh sach */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException
    {
        SessionUserDTO user = teacher(request, response);
        if (user == null) return;
        try {
            int assignmentId = id(request, "assignmentId");
            render(request, response, user.getId(), assignmentId);
        } catch (NoSuchElementException error) {
            response.sendError(404, error.getMessage());
        } catch (IllegalArgumentException error) {
            response.sendError(400, error.getMessage());
        } catch (SQLException error) {
            log("Could not load teacher scopes", error);
            response.sendError(503, "Could not load scopes. Check the database migration and try again.");
        }
    }

    /** HuyLQ update: CRUD scope va giao task voi CSRF va quyen Teacher */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException
    {
        request.setCharacterEncoding("UTF-8");
        SessionUserDTO user = teacher(request, response);
        if (user == null) return;
        if (!AuthFormUtil.validCsrf(request.getSession(false), request.getParameter("csrfToken"))) {
            response.sendError(403, "Invalid CSRF token. Reload the page and try again.");
            return;
        }
        int assignmentId;
        try {
            assignmentId = id(request, "assignmentId");
        } catch (IllegalArgumentException error) {
            response.sendError(400, error.getMessage());
            return;
        }
        boolean tasksPage = request.getServletPath().endsWith("/tasks");
        if (!tasksPage && !request.getServletPath().endsWith("/scope")) {
            response.sendError(405);
            return;
        }
        try {
            String action = request.getParameter("action");
            if (tasksPage) {
                if ("delete".equals(action)) {
                    service.deleteTask(assignmentId, user.getId(), id(request, "taskId"));
                } else if ("save".equals(action)) {
                    Integer taskId = optionalId(request, "taskId");
                    service.saveTask(
                        assignmentId,
                        user.getId(),
                        taskId,
                        request.getParameter("taskName"),
                        request.getParameter("description")
                    );
                } else {
                    throw new IllegalArgumentException("Invalid task action.");
                }
                request.getSession().setAttribute("teacherScopeSuccess", "Task assignment saved.");
                response.sendRedirect(
                    request.getContextPath() + "/teacher/assignment/tasks?assignmentId=" + assignmentId
                );
            } else {
                if ("delete".equals(action)) {
                    service.deleteScope(assignmentId, user.getId(), id(request, "scopeId"));
                } else if ("save".equals(action)) {
                    TeacherScopeForm form = new TeacherScopeForm(
                        optionalId(request, "scopeId"),
                        request.getParameter("title"),
                        com.example.ams.util.ScopeItemUtil.join(
                            request.getParameterValues("objectives"),
                            "Learning objectives",
                            2000
                        ),
                        com.example.ams.util.ScopeItemUtil.join(
                            request.getParameterValues("references"),
                            "Reference materials",
                            4000
                        ),
                        null,
                        request.getParameter("status")
                    );
                    service.saveScope(assignmentId, user.getId(), form);
                } else {
                    throw new IllegalArgumentException("Invalid scope action.");
                }
                request.getSession().setAttribute("teacherScopeSuccess", "Scope saved.");
                response.sendRedirect(
                    request.getContextPath() + "/teacher/assignment/scopes?assignmentId=" + assignmentId
                );
            }
        } catch (NoSuchElementException error) {
            response.sendError(404, error.getMessage());
        } catch (IllegalArgumentException error) {
            request.setAttribute("formError", error.getMessage());
            renderAfterError(request, response, user.getId(), assignmentId);
        } catch (SQLException error) {
            log("Could not save teacher scope or task", error);
            request.setAttribute("formError", "Could not save changes. Please try again.");
            renderAfterError(request, response, user.getId(), assignmentId);
        }
    }

    /** HuyLQ update: Nap view model va giu lai du lieu form khi validate that bai */
    private void render(HttpServletRequest request, HttpServletResponse response, int teacherId, int assignmentId)
        throws SQLException, ServletException, IOException
    {
        boolean tasksPage = request.getServletPath().endsWith("/tasks");
        Integer scopeId = tasksPage ? null : optionalId(request, "scopeId");
        Map<String, Object> page = service.page(assignmentId, teacherId, scopeId);
        page.forEach(request::setAttribute);
        request.setAttribute("csrfToken", AuthFormUtil.csrf(request.getSession()));
        Object success = request.getSession().getAttribute("teacherScopeSuccess");
        if (success != null) {
            request.setAttribute("success", success);
            request.getSession().removeAttribute("teacherScopeSuccess");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> assignment = (Map<String, Object>) page.get("assignment");
        Map<String, Object> form = new HashMap<>();
        if (tasksPage) {
            Integer taskId = optionalId(request, "taskId");
            if (taskId != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> tasks = (List<Map<String, Object>>) page.get("tasks");
                Map<String, Object> task = tasks
                    .stream()
                    .filter(item -> ((Number) item.get("task_id")).intValue() == taskId)
                    .findFirst()
                    .orElseThrow(() -> new NoSuchElementException("Task not found in this assignment."));
                form.putAll(task);
                form.put("taskName", task.get("task_name"));
                request.setAttribute("taskReadOnly", !Boolean.TRUE.equals(task.get("editable")));
            }
            copySubmitted(request, form, "taskName", "description");
        } else {
            form.put("title", assignment.get("title"));
            form.put("objectives", assignment.get("description"));
            form.put("status", "ACTIVE");
            if (scopeId != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> scope = (Map<String, Object>) page.get("scope");
                form.putAll(scope);
                form.put("references", scope.get("reference_materials"));
            }
            copySubmitted(request, form, "title", "status");
            // HuyLQ update: Giu nguyen tung muc da nhap khi form loi hoac tach noi dung cu khi mo sua
            boolean submitted =
                request.getAttribute("formError") != null && "save".equals(request.getParameter("action"));
            for (String field : List.of("objectives", "references")) {
                String[] values = submitted ? request.getParameterValues(field) : null;
                request.setAttribute(
                    field + "Items",
                    submitted
                        ? values == null
                            ? List.of("")
                            : Arrays.asList(values)
                        : com.example.ams.util.ScopeItemUtil.split(form.get(field))
                );
            }
        }
        request.setAttribute("form", form);
        String view = tasksPage
            ? "tasks.jsp"
            : request.getServletPath().endsWith("/scope")
              ? "scope-form.jsp"
              : "scopes.jsp";
        request.getRequestDispatcher("/WEB-INF/views/teacher-scope/" + view).forward(request, response);
    }

    /** HuyLQ update: Hien thi lai form va thong bao khi khong the luu */
    private void renderAfterError(
        HttpServletRequest request,
        HttpServletResponse response,
        int teacherId,
        int assignmentId
    ) throws ServletException, IOException {
        try {
            render(request, response, teacherId, assignmentId);
        } catch (NoSuchElementException error) {
            response.sendError(404, error.getMessage());
        } catch (IllegalArgumentException error) {
            response.sendError(400, error.getMessage());
        } catch (SQLException error) {
            log("Could not reload teacher scope form", error);
            response.sendError(503, "Unable to load scope data.");
        }
    }

    /** HuyLQ update: Chi Teacher dang dang nhap duoc truy cap cac thao tac nay */
    private SessionUserDTO teacher(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute("user");
        if (!(user instanceof SessionUserDTO teacher)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return null;
        }
        if (!"TEACHER".equalsIgnoreCase(teacher.getRole())) {
            response.sendError(403);
            return null;
        }
        return teacher;
    }

    /** HuyLQ update: Giu cac gia tri nguoi dung da nhap khi luu that bai */
    private void copySubmitted(HttpServletRequest request, Map<String, Object> form, String... names) {
        if (request.getAttribute("formError") == null || !"save".equals(request.getParameter("action"))) return;
        for (String name : names) form.put(name, request.getParameter(name));
    }

    /** HuyLQ update: Doc ID bat buoc va kiem tra so nguyen duong */
    private int id(HttpServletRequest request, String name) {
        return StudentWorkflowValidationUtil.positiveId(request.getParameter(name), name);
    }

    /** HuyLQ update: Doc ID tuy chon cho thao tac tao moi hoac chinh sua */
    private Integer optionalId(HttpServletRequest request, String name) {
        return StudentWorkflowValidationUtil.optionalPositiveId(request.getParameter(name), name);
    }
}
