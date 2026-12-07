package com.example.ams.controller;

import com.example.ams.dao.StudentScopeDAO;
import com.example.ams.dto.SessionUserDTO;
import com.example.ams.dto.StudentScopeDTO;
import com.example.ams.service.TaskService;
import com.example.ams.util.StudentWorkflowValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = { "/student/scopes", "/student/scopes/detail", "/scopes" })
public class ScopeController extends HttpServlet {

    private final StudentScopeDAO scopeDAO = new StudentScopeDAO();

    /** HuyLQ update: Hien thi the assignment theo hoc ky va scope task tren cung mot trang */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        SessionUserDTO user = session == null ? null : (SessionUserDTO) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }
        if (!"STUDENT".equalsIgnoreCase(user.getRole())) {
            resp.sendError(403);
            return;
        }
        try {
            // HuyLQ update: Link scope cu duoc chuyen ve trang assignment sau khi kiem tra quyen
            if (req.getParameter("scopeId") != null) {
                int scopeId = StudentWorkflowValidationUtil.positiveId(req.getParameter("scopeId"), "scopeId");
                StudentScopeDTO scope = scopeDAO.findVisibleById(user.getId(), scopeId);
                if (scope == null) {
                    resp.sendError(404);
                    return;
                }
                resp.sendRedirect(req.getContextPath() + "/student/scopes?assignmentId=" + scope.getAssignmentId());
                return;
            }
            Integer assignmentId = StudentWorkflowValidationUtil.optionalPositiveId(
                req.getParameter("assignmentId"),
                "assignmentId"
            );
            var assignments = scopeDAO.findAssignments(user.getId());
            Integer semesterId = StudentWorkflowValidationUtil.optionalPositiveId(
                req.getParameter("semesterId"),
                "semesterId"
            );
            var semesters = new java.util.LinkedHashMap<Integer, java.util.Map<String, Object>>();
            for (var item : assignments) {
                int id = ((Number) item.get("semester_id")).intValue();
                var semester = new java.util.LinkedHashMap<String, Object>();
                semester.put("id", id);
                semester.put("name", item.get("semester_name"));
                semester.put("start", item.get("semester_start"));
                semester.put("end", item.get("semester_end"));
                semesters.putIfAbsent(id, semester);
            }
            // HuyLQ update: Chi chap nhan ky co assignment ma sinh vien duoc phep xem
            if (semesterId != null && !semesters.containsKey(semesterId)) {
                resp.sendError(400, "Semester is not available to your account.");
                return;
            }
            if (assignmentId != null) {
                var assignment = assignments
                    .stream()
                    .filter(item -> ((Number) item.get("id")).intValue() == assignmentId)
                    .findFirst()
                    .orElse(null);
                if (assignment == null) {
                    resp.sendError(404);
                    return;
                }
                int assignmentSemester = ((Number) assignment.get("semester_id")).intValue();
                if (semesterId != null && semesterId != assignmentSemester) {
                    resp.sendError(400, "Select an assignment in the selected semester.");
                    return;
                }
                semesterId = assignmentSemester;
                req.setAttribute("assignment", assignment);
                req.setAttribute(
                    "scopes",
                    scopeDAO
                        .findVisibleByStudent(user.getId())
                        .stream()
                        .filter(scope -> scope.getAssignmentId() == assignmentId)
                        .toList()
                );
                req.setAttribute(
                    "tasks",
                    TaskService.INSTANCE.getTasksByStudent(user.getId(), assignmentId, "ALL", null)
                );
                for (String key : new String[] { "flashSuccess", "flashError" }) {
                    req.setAttribute(key, session.getAttribute(key));
                    session.removeAttribute(key);
                }
            }
            // HuyLQ update: Mac dinh ky chua ngay hien tai neu co neu khong lay ky moi nhat
            if (semesterId == null && !semesters.isEmpty()) {
                java.time.LocalDate today = java.time.LocalDate.now();
                semesterId = semesters.keySet().iterator().next();
                for (var semester : semesters.values()) {
                    java.sql.Date start = (java.sql.Date) semester.get("start");
                    java.sql.Date end = (java.sql.Date) semester.get("end");
                    if (
                        start != null &&
                        end != null &&
                        !today.isBefore(start.toLocalDate()) &&
                        !today.isAfter(end.toLocalDate())
                    ) {
                        semesterId = (Integer) semester.get("id");
                        break;
                    }
                }
            }
            Integer selectedSemester = semesterId;
            req.setAttribute("semesters", new java.util.ArrayList<>(semesters.values()));
            req.setAttribute("selectedSemesterId", selectedSemester);
            var visibleAssignments = assignments
                .stream()
                .filter(
                    item ->
                        selectedSemester != null && ((Number) item.get("semester_id")).intValue() == selectedSemester
                )
                .toList();
            req.setAttribute("assignments", visibleAssignments);
            // HuyLQ update: Gom assignment theo ma mon de moi mon hien thi thanh mot hang rieng
            var subjectGroups = new java.util.TreeMap<String, java.util.List<java.util.Map<String, Object>>>();
            for (var item : visibleAssignments) {
                String subjectCode = (String) item.get("subject_code");
                subjectGroups.computeIfAbsent(subjectCode, key -> new java.util.ArrayList<>()).add(item);
            }
            req.setAttribute("assignmentGroups", subjectGroups);
            req.getRequestDispatcher("/WEB-INF/views/scope/list.jsp").forward(req, resp);
        } catch (IllegalArgumentException error) {
            resp.sendError(400, error.getMessage());
        } catch (Exception error) {
            log("Could not load assignment scope and tasks", error);
            resp.sendError(500);
        }
    }

    /** HuyLQ update: Trang scope chi doc noi dung va tu choi POST */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendError(405);
    }
}
