package com.example.ams.dao;

import com.example.ams.dto.StudentScopeDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * [SWP-SCOPE-DAO-SECURITY] PHÂN QUYỀN TRUY VẤN SCOPE CỦA SINH VIÊN
 * WHAT: Chỉ truy vấn các scope được giao cho lớp hoặc nhóm mà sinh viên đang tham gia ACTIVE.
 * WHY: Ngăn chặn tuyệt đối việc rò rỉ dữ liệu bài tập hoặc task giữa các sinh viên/nhóm khác nhau.
 * HOW: Nối biểu thức SQL VISIBLE_TO_STUDENT vào mệnh đề WHERE của mọi câu query.
 */
public class StudentScopeDAO extends BaseDAO {

    /** HuyLQ update: Lay assignment va hoc ky sinh vien duoc xem de loc cac the theo ky */
    public List<java.util.Map<String, Object>> findAssignments(int studentId) throws SQLException {
        String sql = """
        SELECT a.assignment_id AS id, a.title, a.description, a.start_date, a.due_date,
               a.status, c.class_code, c.class_name, sub.code AS subject_code, sub.name AS subject_name,
               sem.setting_id AS semester_id, sem.name AS semester_name,
               sem.start_date AS semester_start, sem.end_date AS semester_end
        FROM assignments a JOIN classes c ON c.class_id=a.class_id
        JOIN settings sem ON sem.setting_id=c.semester_id
        JOIN assignment_templates at ON at.template_id=a.template_id
        JOIN settings sub ON sub.setting_id=at.subject_id
        WHERE UPPER(a.status) IN ('ACTIVE','PUBLISHED','CLOSED','COMPLETED')
          AND EXISTS (SELECT 1 FROM class_students cs WHERE cs.class_id=a.class_id
            AND cs.user_id=? AND UPPER(cs.status) IN ('ACTIVE','ENROLLED','COMPLETED'))
        ORDER BY sem.start_date DESC NULLS LAST, a.due_date, a.assignment_id
        """;
        List<java.util.Map<String, Object>> result = new ArrayList<>();
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
                    for (int column = 1; column <= rows.getMetaData().getColumnCount(); column++) {
                        row.put(rows.getMetaData().getColumnLabel(column), rows.getObject(column));
                    }
                    result.add(row);
                }
            }
        }
        return result;
    }

    // [SQL-SECURITY-CONDITION] Điều kiện lọc scope cá nhân hoặc scope nhóm theo studentId
    private static final String VISIBLE_TO_STUDENT = """
    ((s.group_id IS NULL AND (s.student_id IS NULL OR s.student_id = ?) AND EXISTS (
        SELECT 1 FROM class_students cs WHERE cs.class_id = a.class_id AND cs.user_id = ? AND UPPER(cs.status) IN ('ACTIVE','ENROLLED','COMPLETED')
    )) OR (s.group_id IS NOT NULL AND EXISTS (
        SELECT 1 FROM group_students gs
        WHERE gs.group_id = s.group_id AND gs.user_id = ? AND UPPER(gs.status) = 'ACTIVE'
    )))
    """;

    /**
     * Lấy danh sách scope của các lớp/nhóm sinh viên tham gia, kèm tổng task và
     * task hoàn thành.
     */
    /** HuyLQ update: Lay scope dung lop va sap xep CLO theo so tang dan trong tung assignment */
    public List<StudentScopeDTO> findVisibleByStudent(int studentId) throws SQLException {
        List<StudentScopeDTO> scopes = new ArrayList<>();
        String sql =
            "SELECT s.assignment_id, s.scope_id, s.scope_type, s.status, COALESCE(s.scope_title,a.title) AS title, s.learning_objectives AS description, s.reference_materials, s.assessment_criteria, a.due_date, " +
            "c.class_id, at.subject_id, sub.code AS subject_code, c.class_name, g.group_name, 0 AS task_count, " +
            "0 AS completed_count " +
            "FROM assignment_scopes s JOIN assignments a ON a.assignment_id = s.assignment_id " +
            "JOIN classes c ON c.class_id = a.class_id LEFT JOIN groups g ON g.group_id = s.group_id " +
            "JOIN assignment_templates at ON at.template_id=a.template_id JOIN settings sub ON sub.setting_id=at.subject_id " +
            "WHERE s.scope_type='CLASS' AND UPPER(a.status) IN ('PUBLISHED', 'ACTIVE', 'CLOSED', 'COMPLETED') AND (" +
            VISIBLE_TO_STUDENT +
            ") " +
            "GROUP BY s.scope_id, a.assignment_id, c.class_id, g.group_id, at.subject_id, sub.code " +
            "ORDER BY a.due_date ASC, a.assignment_id, " +
            "CASE WHEN UPPER(TRIM(s.scope_title)) ~ '^CLO[[:space:]]*[0-9]+$' " +
            "THEN SUBSTRING(TRIM(s.scope_title) FROM '[0-9]+')::numeric END NULLS LAST, " +
            "LOWER(COALESCE(s.scope_title,a.title)), s.scope_id";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, studentId);
            ps.setInt(3, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) scopes.add(map(rs));
            }
        }
        return scopes;
    }

    /** Lấy một scope theo ID chỉ khi scope thuộc lớp/nhóm sinh viên được xem. */
    /** HuyLQ update: Lay chi tiet scope sau khi kiem tra ghi danh */
    public StudentScopeDTO findVisibleById(int studentId, int scopeId) throws SQLException {
        String sql =
            "SELECT s.assignment_id, s.scope_id, s.scope_type, s.status, COALESCE(s.scope_title,a.title) AS title, s.learning_objectives AS description, s.reference_materials, s.assessment_criteria, a.due_date, " +
            "c.class_id, at.subject_id, sub.code AS subject_code, c.class_name, g.group_name, 0 AS task_count, " +
            "0 AS completed_count " +
            "FROM assignment_scopes s JOIN assignments a ON a.assignment_id = s.assignment_id " +
            "JOIN classes c ON c.class_id = a.class_id LEFT JOIN groups g ON g.group_id = s.group_id " +
            "JOIN assignment_templates at ON at.template_id=a.template_id JOIN settings sub ON sub.setting_id=at.subject_id " +
            "WHERE s.scope_type='CLASS' AND s.scope_id = ? AND UPPER(a.status) IN ('PUBLISHED', 'ACTIVE', 'CLOSED', 'COMPLETED') AND (" +
            VISIBLE_TO_STUDENT +
            ") " +
            "GROUP BY s.scope_id, a.assignment_id, c.class_id, g.group_id, at.subject_id, sub.code";
        try (Connection conn = getDbConn(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, scopeId);
            ps.setInt(2, studentId);
            ps.setInt(3, studentId);
            ps.setInt(4, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * Ánh xạ một dòng kết quả SQL thành DTO scope để controller chuyển cho trang
     * JSP.
     */
    private StudentScopeDTO map(ResultSet rs) throws SQLException {
        StudentScopeDTO scope = new StudentScopeDTO();
        scope.setScopeId(rs.getInt("scope_id"));
        scope.setAssignmentId(rs.getInt("assignment_id"));
        scope.setClassId(rs.getInt("class_id"));
        scope.setSubjectId(rs.getInt("subject_id"));
        scope.setSubjectCode(rs.getString("subject_code"));
        scope.setScopeType(rs.getString("scope_type"));
        scope.setStatus(rs.getString("status"));
        scope.setTitle(rs.getString("title"));
        scope.setDescription(rs.getString("description"));
        scope.setReferences(rs.getString("reference_materials"));
        scope.setCriteria(rs.getString("assessment_criteria"));
        scope.setClassName(rs.getString("class_name"));
        scope.setGroupName(rs.getString("group_name"));
        Timestamp due = rs.getTimestamp("due_date");
        if (due != null) scope.setDueDate(due.toLocalDateTime());
        scope.setTaskCount(rs.getInt("task_count"));
        scope.setCompletedTaskCount(rs.getInt("completed_count"));
        return scope;
    }
}
