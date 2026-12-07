package com.example.ams.controller;

import com.example.ams.dao.StudentWorkflowDAO;
import com.example.ams.dto.SessionUserDTO;
import com.example.ams.dto.TaskDTO;
import com.example.ams.service.TaskService;
import com.example.ams.util.StudentWorkflowValidationUtil;
import com.example.ams.util.StudentWorkflowViewUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/student/time-logs", "/student/time-logs/detail", "/timelogs"})
public class TimeLogController extends HttpServlet {
    /** HuyLQ update: Xem task da xong theo lop va lich su xu ly tu du lieu hien co */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        SessionUserDTO user = session == null ? null : (SessionUserDTO) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            response.sendError(403);
            return;
        }
        try {
            var tasks = TaskService.INSTANCE.getTasksByStudent(user.getId(), null, "COMPLETED", null);
            if (request.getServletPath().endsWith("/detail")) {
                int taskId = StudentWorkflowValidationUtil.positiveId(request.getParameter("taskId"), "taskId");
                TaskDTO task = tasks.stream().filter(item -> item.getTaskId() == taskId).findFirst().orElse(null);
                if (task == null) {
                    response.sendError(404);
                    return;
                }
                var dao = new StudentWorkflowDAO();
                request.setAttribute("task", task);
                request.setAttribute("events", dao.taskEvents(taskId, user.getId()));
                request.setAttribute("submissions", dao.submissions(task.getAssignmentId(), user.getId()));
                request.getRequestDispatcher("/WEB-INF/views/timelog/detail.jsp").forward(request, response);
                return;
            }
            Integer[] selection = StudentWorkflowViewUtil.prepare(request, user.getId());
            request.setAttribute("completedTasks", tasks.stream()
                    .filter(item -> selection[0] != null && item.getClassId() == selection[0])
                    .sorted(java.util.Comparator.comparing(TaskDTO::getCompletedAt,
                            java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                    .toList());
            request.getRequestDispatcher("/WEB-INF/views/timelog/list.jsp").forward(request, response);
        } catch (IllegalArgumentException error) {
            response.sendError(400, error.getMessage());
        } catch (SQLException error) {
            throw new ServletException("Could not load task history", error);
        }
    }

    /** HuyLQ update: Lich su duoc ghi tu thao tac thuc te va chi cho phep xem */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendError(405);
    }
}
