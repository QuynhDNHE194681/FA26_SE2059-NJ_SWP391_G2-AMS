package com.example.ams.controller;

import com.example.ams.dto.SessionUserDTO;
import com.example.ams.dto.TaskDTO;
import com.example.ams.service.TaskService;
import com.example.ams.util.StudentWorkflowValidationUtil;
import com.example.ams.util.StudentWorkflowViewUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = { "/student/tasks", "/student/tasks/detail", "/tasks" })
public class TaskController extends HttpServlet {

    private final TaskService taskService = TaskService.INSTANCE;

    /** HuyLQ update: Hien thi task list hoac task detail sau khi validate bo loc va quyen sinh vien */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        SessionUserDTO user = session == null ? null : (SessionUserDTO) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            if ("/student/tasks/detail".equals(req.getServletPath())) {
                showTaskDetail(req, resp, session, user.getId());
                return;
            }
            showTaskList(req, resp, session, user.getId());
        } catch (java.sql.SQLException error) {
            throw new ServletException("Could not load class and subject selections", error);
        } catch (IllegalArgumentException error) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, error.getMessage());
        }
    }

    /** HuyLQ update: Nap task list va thong ke trang thai theo bo loc da duoc kiem tra */
    private void showTaskList(HttpServletRequest req, HttpServletResponse resp, HttpSession session, int studentId)
        throws ServletException, IOException, java.sql.SQLException
    {
        Integer[] selection = StudentWorkflowViewUtil.prepare(req, studentId);
        String keyword = StudentWorkflowValidationUtil.keyword(req.getParameter("keyword"));
        String status = "ALL";
        Integer assignmentId = StudentWorkflowValidationUtil.optionalPositiveId(
            req.getParameter("assignmentId"),
            "assignmentId"
        );
        var assignments = new com.example.ams.dao.StudentWorkflowDAO().assignments(studentId);
        if (
            assignmentId != null &&
            assignments.stream().noneMatch(a -> ((Number) a.get("id")).intValue() == assignmentId)
        ) {
            throw new IllegalArgumentException("This assignment is not available to your account.");
        }
        if (assignmentId != null) {
            var selected = assignments
                .stream()
                .filter(a -> ((Number) a.get("id")).intValue() == assignmentId)
                .findFirst()
                .orElseThrow();
            if (
                (selection[0] != null && selection[0] != ((Number) selected.get("class_id")).intValue()) ||
                (selection[1] != null && selection[1] != ((Number) selected.get("subject_id")).intValue())
            ) {
                throw new IllegalArgumentException("Select an assignment in the selected class and subject.");
            }
            selection[0] = ((Number) selected.get("class_id")).intValue();
            selection[1] = ((Number) selected.get("subject_id")).intValue();
            req.setAttribute("selectedClassId", selection[0]);
            req.setAttribute("selectedSubjectId", selection[1]);
            req.setAttribute(
                "workflowSubjects",
                new com.example.ams.dao.StudentWorkflowDAO().subjects(studentId, selection[0])
            );
        }
        req.setAttribute(
            "taskAssignments",
            assignments
                .stream()
                .filter(
                    a ->
                        selection[0] != null &&
                        selection[1] != null &&
                        ((Number) a.get("class_id")).intValue() == selection[0] &&
                        ((Number) a.get("subject_id")).intValue() == selection[1]
                )
                .toList()
        );
        List<TaskDTO> tasks = taskService
            .getTasksByStudent(studentId, assignmentId, status, keyword)
            .stream()
            .filter(
                item ->
                    assignmentId != null ||
                    (selection[0] != null &&
                        selection[1] != null &&
                        item.getClassId() == selection[0] &&
                        item.getSubjectId() == selection[1])
            )
            .toList();
        req.setAttribute("taskList", tasks);
        req.setAttribute("totalCount", tasks.size());
        req.setAttribute("currentKeyword", keyword == null ? "" : keyword);
        req.setAttribute("currentStatus", status);
        req.setAttribute("currentAssignmentId", assignmentId == null ? "" : assignmentId);
        takeFlashMessages(req, session);
        req.getRequestDispatcher("/WEB-INF/views/task/list.jsp").forward(req, resp);
    }

    /** HuyLQ update: Kiem tra quyen task cu va chuyen den trang scope task cua assignment */
    private void showTaskDetail(HttpServletRequest req, HttpServletResponse resp, HttpSession session, int studentId)
        throws ServletException, IOException
    {
        int taskId = StudentWorkflowValidationUtil.positiveId(req.getParameter("taskId"), "taskId");
        TaskDTO task = taskService
            .getTasksByStudent(studentId, null, "ALL", null)
            .stream()
            .filter(item -> item.getTaskId() != null && item.getTaskId() == taskId)
            .findFirst()
            .orElse(null);
        if (task == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Task not found.");
            return;
        }
        // HuyLQ update: Link task detail cu mo trang assignment gom scope va task
        resp.sendRedirect(req.getContextPath() + "/student/scopes?assignmentId=" + task.getAssignmentId());
    }

    /**
     * MinhPT original doPost
     * protected void doPost(...) {
     *     phan nhanh create update advance-status delete va log-time
     * }
     */
    /** HuyLQ update: Task phia sinh vien chi de xem nen tu choi moi yeu cau thay doi */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Student tasks are read-only.");
    }

    /** HuyLQ update: Chuyen flash message tu session sang request va xoa sau mot lan doc */
    private void takeFlashMessages(HttpServletRequest req, HttpSession session) {
        Object success = session.getAttribute("flashSuccess");
        Object error = session.getAttribute("flashError");
        if (success != null) {
            req.setAttribute("flashSuccess", success);
            session.removeAttribute("flashSuccess");
        }
        if (error != null) {
            req.setAttribute("flashError", error);
            session.removeAttribute("flashError");
        }
    }
}
