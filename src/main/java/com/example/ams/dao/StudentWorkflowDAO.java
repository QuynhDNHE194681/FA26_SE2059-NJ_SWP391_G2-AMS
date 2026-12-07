package com.example.ams.dao;

import java.sql.*;
import java.util.*;

/** HuyLQ update: Doc lop mon va lich su cua sinh vien tu cac bang hien co */
public class StudentWorkflowDAO extends BaseDAO {

    /** HuyLQ update: Chi lay lop sinh vien da ghi danh */
    public List<Map<String, Object>> classes(int studentId) throws SQLException {
        return query(
            "SELECT c.class_id AS id, c.class_code AS code, c.class_name AS name " +
                "FROM classes c JOIN class_students cs ON cs.class_id=c.class_id " +
                "WHERE cs.user_id=? AND UPPER(cs.status) IN ('ACTIVE','ENROLLED','COMPLETED') ORDER BY c.class_code",
            studentId
        );
    }

    /** HuyLQ update: Mon thuoc lop da ghi danh va duoc gan qua class_subjects */
    public List<Map<String, Object>> subjects(int studentId, int classId) throws SQLException {
        return query(
            "SELECT sub.setting_id AS id, sub.code, sub.name FROM class_subjects cs " +
                "JOIN settings sub ON sub.setting_id=cs.subject_id AND sub.type='SUBJECT' " +
                "WHERE cs.class_id=? AND EXISTS (SELECT 1 FROM class_students en " +
                "WHERE en.class_id=cs.class_id AND en.user_id=? " +
                "AND UPPER(en.status) IN ('ACTIVE','ENROLLED','COMPLETED')) ORDER BY sub.code",
            classId,
            studentId
        );
    }

    /** HuyLQ update: Lay de bai rubric va thong tin lop mon sau khi controller da kiem tra scope */
    public Map<String, Object> brief(int scopeId) throws SQLException {
        List<Map<String, Object>> rows = query(
            "SELECT a.assignment_id, a.class_id, at.subject_id, " +
                "a.start_date, a.due_date, s.assessment_criteria AS rubric, s.reference_materials, u.full_name AS teacher, sub.code AS subject_code, " +
                "sub.name AS subject_name, c.class_code FROM assignment_scopes s " +
                "JOIN assignments a ON a.assignment_id=s.assignment_id " +
                "JOIN assignment_templates at ON at.template_id=a.template_id " +
                "JOIN settings sub ON sub.setting_id=at.subject_id " +
                "JOIN classes c ON c.class_id=a.class_id JOIN users u ON u.user_id=a.teacher_id WHERE s.scope_id=?",
            scopeId
        );
        return rows.isEmpty() ? Map.of() : rows.get(0);
    }

    /** HuyLQ update: Moc bat dau hoan thanh task duoc luu trong audit_logs */
    public List<Map<String, Object>> taskEvents(int taskId, int studentId) throws SQLException {
        return query(
            "SELECT action, created_at AS time, detail FROM audit_logs WHERE target_entity='TASK' " +
                "AND target_id=? AND user_id=? AND action IN ('TASK_STARTED','TASK_COMPLETED') " +
                "ORDER BY created_at, audit_log_id",
            taskId,
            studentId
        );
    }

    /** HuyLQ update: Lay bai nop cua dung ca nhan hoac nhom trong assignment */
    public List<Map<String, Object>> submissions(int assignmentId, int studentId) throws SQLException {
        return query(
            "SELECT sub.submission_id AS id, sub.submitted_at AS time, sub.status, sub.submission_link " +
                "FROM submissions sub WHERE sub.assignment_id=? AND sub.status<>'DRAFT' AND sub.submitted_at IS NOT NULL " +
                "AND (sub.student_id=? OR EXISTS (SELECT 1 FROM group_students gs WHERE gs.group_id=sub.group_id " +
                "AND gs.user_id=? AND UPPER(gs.status)='ACTIVE')) " +
                "AND EXISTS (SELECT 1 FROM assignments a JOIN class_students cs ON cs.class_id=a.class_id " +
                "WHERE a.assignment_id=sub.assignment_id AND cs.user_id=? AND UPPER(cs.status) IN ('ACTIVE','ENROLLED','COMPLETED')) " +
                "ORDER BY sub.submitted_at,sub.submission_id",
            assignmentId,
            studentId,
            studentId,
            studentId
        );
    }

    /** HuyLQ update: Lay assignment sinh vien duoc xem ke ca khi chua tao scope */
    public List<Map<String, Object>> assignments(int studentId) throws SQLException {
        return query(
            "SELECT a.assignment_id AS id,a.title,a.class_id,at.subject_id FROM assignments a " +
                "JOIN assignment_templates at ON at.template_id=a.template_id " +
                "WHERE UPPER(a.status) IN ('ACTIVE','PUBLISHED','CLOSED','COMPLETED') AND EXISTS " +
                "(SELECT 1 FROM class_students cs WHERE cs.class_id=a.class_id AND cs.user_id=? " +
                "AND UPPER(cs.status) IN ('ACTIVE','ENROLLED','COMPLETED')) ORDER BY a.due_date,a.assignment_id",
            studentId
        );
    }

    /** HuyLQ update: Anh xa cot SQL thanh map de JSP doc bang EL */
    private List<Map<String, Object>> query(String sql, Object... parameters) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setObject(i + 1, parameters[i]);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= result.getMetaData().getColumnCount(); i++) {
                        row.put(result.getMetaData().getColumnLabel(i), result.getObject(i));
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }
}
