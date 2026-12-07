package com.example.ams.dao;

import com.example.ams.dto.TaskDTO;
import com.example.ams.entity.Task;
import java.sql.*;
import java.util.*;

/** HuyLQ update: Doc task chung ca lop va task cu cua sinh vien theo assignment */
public class TaskDAO extends BaseDAO {

    private static final String ENROLLED =
        " EXISTS (SELECT 1 FROM class_students cs WHERE cs.class_id=a.class_id AND cs.user_id=? AND UPPER(cs.status) IN ('ACTIVE','ENROLLED','COMPLETED')) ";
    private static final String WRITABLE =
        " UPPER(a.status) IN ('ACTIVE','PUBLISHED') AND CURRENT_TIMESTAMP BETWEEN a.start_date AND a.due_date " +
        "AND EXISTS (SELECT 1 FROM class_students cs JOIN classes c ON c.class_id=cs.class_id JOIN settings sem ON sem.setting_id=c.semester_id " +
        "WHERE cs.class_id=a.class_id AND cs.user_id=t.assignee_id AND UPPER(cs.status) IN ('ACTIVE','ENROLLED') " +
        "AND UPPER(c.status) NOT IN ('CLOSED','COMPLETED') AND UPPER(sem.status) NOT IN ('CLOSED','COMPLETED') " +
        "AND (sem.end_date IS NULL OR sem.end_date>=CURRENT_DATE)) ";

    /** HuyLQ update: Lay task chung cho sinh vien da ghi danh va giu quyen xem task ca nhan cu */
    public List<TaskDTO> findTasksWithFilter(int studentId, Integer assignmentId, String status, String keyword) {
        StringBuilder sql = new StringBuilder(
            """
            SELECT t.*, a.title AS assignment_title, a.class_id, at.subject_id, c.class_name,
                   a.start_date, a.due_date, a.status AS assignment_status,
                   (SELECT MAX(sub.submitted_at) FROM submissions sub
                    WHERE sub.assignment_id=a.assignment_id AND sub.status<>'DRAFT'
                    AND (sub.student_id=t.assignee_id OR EXISTS
                      (SELECT 1 FROM group_students gm WHERE gm.group_id=sub.group_id
                       AND gm.user_id=t.assignee_id AND UPPER(gm.status)='ACTIVE'))) AS latest_submission_at,
            """ +
                "(" +
                WRITABLE +
                ") AS writable FROM tasks t JOIN assignments a ON a.assignment_id=t.assignment_id " +
                "JOIN assignment_templates at ON at.template_id=a.template_id JOIN classes c ON c.class_id=a.class_id " +
                "WHERE (t.assignee_id IS NULL OR t.assignee_id=?) AND " +
                ENROLLED +
                " AND UPPER(a.status) IN ('ACTIVE','PUBLISHED','CLOSED','COMPLETED') "
        );
        List<Object> args = new ArrayList<>(List.of(studentId, studentId));
        if (assignmentId != null) {
            sql.append("AND t.assignment_id=? ");
            args.add(assignmentId);
        }
        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            sql.append("AND UPPER(t.status)=? ");
            args.add(status.toUpperCase(Locale.ROOT));
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (LOWER(t.task_name) LIKE ? OR LOWER(COALESCE(t.description,'')) LIKE ?) ");
            args.add("%" + keyword.toLowerCase(Locale.ROOT) + "%");
            args.add(args.get(args.size() - 1));
        }
        sql.append("ORDER BY a.due_date, t.display_order NULLS LAST, t.task_id");
        List<TaskDTO> tasks = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) p.setObject(i + 1, args.get(i));
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    TaskDTO task = new TaskDTO();
                    task.setTaskId(r.getInt("task_id"));
                    task.setAssignmentId(r.getInt("assignment_id"));
                    task.setTaskName(r.getString("task_name"));
                    task.setDescription(r.getString("description"));
                    task.setStatus(r.getString("status"));
                    task.setDisplayOrder(r.getInt("display_order"));
                    task.setAssignmentTitle(r.getString("assignment_title"));
                    task.setAssignmentStatus(r.getString("assignment_status"));
                    task.setClassId(r.getInt("class_id"));
                    task.setSubjectId(r.getInt("subject_id"));
                    task.setClassName(r.getString("class_name"));
                    task.setStartDate(time(r, "start_date"));
                    task.setDueDate(time(r, "due_date"));
                    task.setCreatedAt(time(r, "created_at"));
                    task.setUpdatedAt(time(r, "updated_at"));
                    task.setCompletedAt(time(r, "completed_at"));
                    task.setLatestSubmissionAt(time(r, "latest_submission_at"));
                    task.setAccessWritable(r.getBoolean("writable"));
                    tasks.add(task);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load assignment tasks", e);
        }
        return tasks;
    }

    /** HuyLQ update: Doc task theo ID de kiem tra trang thai truoc khi chuyen buoc */
    public Task findById(int taskId) {
        try (
            Connection c = getDbConn();
            PreparedStatement p = c.prepareStatement("SELECT * FROM tasks WHERE task_id=?")
        ) {
            p.setInt(1, taskId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                Task t = new Task();
                t.setTaskId(taskId);
                t.setAssignmentId(r.getInt("assignment_id"));
                t.setTaskName(r.getString("task_name"));
                t.setDescription(r.getString("description"));
                t.setStatus(r.getString("status"));
                t.setDisplayOrder(r.getInt("display_order"));
                return t;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load task", e);
        }
    }

    /** HuyLQ update: Chi chu task trong assignment dang mo duoc doi trang thai */
    public boolean isTaskWritableToStudent(int taskId, int studentId) {
        return check(
            "SELECT EXISTS (SELECT 1 FROM tasks t JOIN assignments a ON a.assignment_id=t.assignment_id WHERE t.task_id=? AND t.assignee_id=? AND " +
                WRITABLE +
                ")",
            taskId,
            studentId
        );
    }

    /** HuyLQ update: Kiem tra quyen so huu task theo sinh vien dang dang nhap */
    public boolean isTaskOwnedByStudent(int taskId, int studentId) {
        return check("SELECT EXISTS(SELECT 1 FROM tasks WHERE task_id=? AND assignee_id=?)", taskId, studentId);
    }

    /** HuyLQ update: Time log chi gan voi task cua sinh vien con duoc phep thuc hien */
    public boolean isTaskAvailableForTimeLog(int taskId, int studentId) {
        Task t = findById(taskId);
        return (
            t != null &&
            Set.of("PENDING", "IN_PROGRESS").contains(t.getStatus()) &&
            isTaskWritableToStudent(taskId, studentId)
        );
    }

    /** HuyLQ update: Doi trang thai dung thu tu va ghi lich su trong cung transaction */
    public boolean updateOwnedStatus(int taskId, int studentId, String current, String next) {
        if (
            !("PENDING".equals(current) && "IN_PROGRESS".equals(next)) &&
            !("IN_PROGRESS".equals(current) && "COMPLETED".equals(next))
        ) return false;
        String sql =
            "UPDATE tasks t SET status=?,completed_at=CASE WHEN ?='COMPLETED' THEN CURRENT_TIMESTAMP ELSE t.completed_at END,updated_at=CURRENT_TIMESTAMP " +
            "FROM assignments a WHERE a.assignment_id=t.assignment_id AND t.task_id=? AND t.assignee_id=? AND t.status=? AND " +
            WRITABLE;
        try (Connection c = getDbConn()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement(sql)) {
                    p.setString(1, next);
                    p.setString(2, next);
                    p.setInt(3, taskId);
                    p.setInt(4, studentId);
                    p.setString(5, current);
                    if (p.executeUpdate() != 1) {
                        c.rollback();
                        return false;
                    }
                }
                try (
                    PreparedStatement p = c.prepareStatement(
                        "INSERT INTO audit_logs(user_id,action,target_entity,target_id,detail) VALUES(?,?,'TASK',?,?)"
                    )
                ) {
                    p.setInt(1, studentId);
                    p.setString(2, "COMPLETED".equals(next) ? "TASK_COMPLETED" : "TASK_STARTED");
                    p.setInt(3, taskId);
                    p.setString(4, "COMPLETED".equals(next) ? "Task marked completed" : "Task started");
                    p.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update task status", e);
        }
    }

    /** HuyLQ update: Doc ket qua kiem tra quyen bang truy van co tham so */
    private boolean check(String sql, int taskId, int studentId) {
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, taskId);
            p.setInt(2, studentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() && r.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not check task access", e);
        }
    }

    /** HuyLQ update: Chuyen timestamp JDBC thanh thoi gian cho giao dien */
    private java.time.LocalDateTime time(ResultSet r, String column) throws SQLException {
        Timestamp t = r.getTimestamp(column);
        return t == null ? null : t.toLocalDateTime();
    }
}
