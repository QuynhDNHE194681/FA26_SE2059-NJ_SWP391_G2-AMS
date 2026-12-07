package com.example.ams.service;

import com.example.ams.dao.TeacherScopeDAO;
import com.example.ams.dto.TeacherScopeForm;
import com.example.ams.util.StudentWorkflowValidationUtil;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/** HuyLQ update: Nghiep vu Teacher quan ly scope va phan cong task */
public class TeacherScopeService {

    private final TeacherScopeDAO dao = new TeacherScopeDAO();

    /** HuyLQ update: Nap scope cua dung assignment va cac doi tuong co the giao bai */
    public Map<String, Object> page(int assignmentId, int teacherId, Integer scopeId) throws SQLException {
        validateIds(assignmentId, teacherId);
        try (Connection connection = dao.openConnection()) {
            Map<String, Object> assignment = requireAssignment(connection, assignmentId, teacherId, false);
            List<Map<String, Object>> scopes = dao.scopes(connection, assignmentId);
            Map<String, Object> page = new HashMap<>();
            page.put("assignment", assignment);
            page.put("scopes", scopes);
            page.put("readOnly", !canManage(assignment));
            if (scopeId != null) {
                Map<String, Object> scope = requireScope(connection, assignmentId, scopeId, false);
                page.put("scope", scope);
                page.put("scopeReadOnly", !canManage(assignment) || closed(scope.get("status")));
            }
            List<Map<String, Object>> tasks = dao.tasks(connection, assignmentId);
            for (Map<String, Object> task : tasks) {
                task.put(
                    "editable",
                    "PENDING".equals(task.get("status")) && !dao.hasTaskHistory(connection, number(task, "task_id"))
                );
            }
            page.put("tasks", tasks);
            return page;
        }
    }

    /** HuyLQ update: Tao sua scope voi validate noi dung doi tuong va trang thai */
    public void saveScope(int assignmentId, int teacherId, TeacherScopeForm form) throws SQLException {
        validateIds(assignmentId, teacherId);
        if (form == null || (form.scopeId() != null && form.scopeId() <= 0)) {
            throw new IllegalArgumentException("Select a valid scope.");
        }
        if (form.status() == null || !Set.of("DEFINED", "ACTIVE", "INACTIVE", "CLOSED").contains(form.status())) {
            throw new IllegalArgumentException("Invalid scope status.");
        }
        TeacherScopeForm clean = new TeacherScopeForm(
            form.scopeId(),
            StudentWorkflowValidationUtil.required(form.title(), "Scope title is required.", 200),
            StudentWorkflowValidationUtil.optional(form.objectives(), "Learning objectives", 2000),
            StudentWorkflowValidationUtil.optional(form.references(), "Reference materials", 4000),
            null,
            form.status()
        );
        try (Connection connection = dao.openConnection()) {
            connection.setAutoCommit(false);
            try {
                Map<String, Object> assignment = requireAssignment(connection, assignmentId, teacherId, true);
                requireManageable(assignment);
                Map<String, Object> old =
                    clean.scopeId() == null ? null : requireScope(connection, assignmentId, clean.scopeId(), true);
                if (old != null && closed(old.get("status"))) {
                    throw new IllegalArgumentException("A closed scope is read-only.");
                }
                if (old == null) dao.createScope(connection, assignmentId, clean);
                else dao.updateScope(connection, assignmentId, clean);
                connection.commit();
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        }
    }

    /** HuyLQ update: Xoa noi dung scope doc lap voi task va bai nop */
    public void deleteScope(int assignmentId, int teacherId, int scopeId) throws SQLException {
        validateIds(assignmentId, teacherId);
        try (Connection connection = dao.openConnection()) {
            connection.setAutoCommit(false);
            try {
                requireManageable(requireAssignment(connection, assignmentId, teacherId, true));
                Map<String, Object> scope = requireScope(connection, assignmentId, scopeId, true);
                if (closed(scope.get("status"))) {
                    throw new IllegalArgumentException("A closed scope cannot be deleted.");
                }
                dao.deleteScope(connection, assignmentId, scopeId);
                connection.commit();
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        }
    }

    /** HuyLQ update: Tao hoac sua mot task dung chung cho ca lop cua assignment */
    public void saveTask(
        int assignmentId,
        int teacherId,
        Integer taskId,
        String name,
        String description
    ) throws SQLException {
        validateIds(assignmentId, teacherId);
        if (taskId != null && taskId <= 0) {
            throw new IllegalArgumentException("Select a valid task.");
        }
        String cleanName = StudentWorkflowValidationUtil.required(name, "Task name is required.", 200);
        String cleanDescription = StudentWorkflowValidationUtil.optional(description, "Description", 1000);
        try (Connection connection = dao.openConnection()) {
            connection.setAutoCommit(false);
            try {
                requireManageable(requireAssignment(connection, assignmentId, teacherId, true));
                if (taskId == null) {
                    dao.createTask(connection, assignmentId, teacherId, cleanName, cleanDescription);
                } else {
                    requirePendingTask(connection, assignmentId, taskId);
                    dao.updateTask(connection, assignmentId, taskId, cleanName, cleanDescription);
                }
                connection.commit();
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        }
    }

    /** HuyLQ update: Xoa task chua duoc sinh vien bat dau */
    public void deleteTask(int assignmentId, int teacherId, int taskId) throws SQLException {
        validateIds(assignmentId, teacherId);
        try (Connection connection = dao.openConnection()) {
            connection.setAutoCommit(false);
            try {
                requireManageable(requireAssignment(connection, assignmentId, teacherId, true));
                requirePendingTask(connection, assignmentId, taskId);
                dao.deleteTask(connection, assignmentId, taskId);
                connection.commit();
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        }
    }

    /** HuyLQ update: Kiem tra Teacher la chu assignment va van duoc phan cong mon */
    private Map<String, Object> requireAssignment(
        Connection connection,
        int assignmentId,
        int teacherId,
        boolean lock
    ) throws SQLException {
        Map<String, Object> assignment = dao.assignment(connection, assignmentId, teacherId, lock);
        if (assignment == null) throw new NoSuchElementException("Assignment not found.");
        return assignment;
    }

    /** HuyLQ update: Ngan ID scope cua assignment khac */
    private Map<String, Object> requireScope(
        Connection connection,
        int assignmentId,
        int scopeId,
        boolean lock
    ) throws SQLException {
        if (scopeId <= 0) throw new IllegalArgumentException("Invalid scope ID.");
        Map<String, Object> scope = dao.scope(connection, assignmentId, scopeId, lock);
        if (scope == null) throw new NoSuchElementException("Scope not found in this assignment.");
        return scope;
    }

    /** HuyLQ update: Bao ve tien do task da thuc hien */
    private void requirePendingTask(Connection connection, int assignmentId, int taskId) throws SQLException {
        if (taskId <= 0) throw new IllegalArgumentException("Invalid task ID.");
        Map<String, Object> task = dao.task(connection, assignmentId, taskId);
        if (task == null) throw new NoSuchElementException("Task not found in this assignment.");
        if (!"PENDING".equals(task.get("status")) || dao.hasTaskHistory(connection, taskId)) {
            throw new IllegalArgumentException(
                "A task that has started or has work history is read-only for the teacher."
            );
        }
    }

    /** HuyLQ update: Cho phep Teacher chuan bi truoc ngay bat dau va khoa sau han nop */
    private boolean canManage(Map<String, Object> assignment) {
        Timestamp due = (Timestamp) assignment.get("due_date");
        return (
            Boolean.TRUE.equals(assignment.get("teacher_assigned")) &&
            Set.of("DRAFT", "ACTIVE", "PUBLISHED").contains(assignment.get("status")) &&
            !closed(assignment.get("class_status")) &&
            !closed(assignment.get("semester_status")) &&
            due != null &&
            !due.toLocalDateTime().isBefore(LocalDateTime.now())
        );
    }

    /** HuyLQ update: Chan thay doi assignment khong con duoc phep quan ly */
    private void requireManageable(Map<String, Object> assignment) {
        if (!canManage(assignment)) {
            throw new IllegalArgumentException(
                "This assignment is closed, overdue, or no longer assigned to you. It is read-only."
            );
        }
    }

    /** HuyLQ update: Nhan dien trang thai da dong hoac hoan thanh */
    private boolean closed(Object status) {
        return "CLOSED".equals(status) || "COMPLETED".equals(status);
    }

    /** HuyLQ update: Kiem tra ID assignment va Teacher truoc khi truy van */
    private void validateIds(int assignmentId, int teacherId) {
        if (assignmentId <= 0 || teacherId <= 0) throw new IllegalArgumentException(
            "Invalid assignment or teacher ID."
        );
    }

    /** HuyLQ update: Lay gia tri so tu dong du lieu JDBC */
    private int number(Map<String, Object> row, String column) {
        return ((Number) row.get(column)).intValue();
    }
}
