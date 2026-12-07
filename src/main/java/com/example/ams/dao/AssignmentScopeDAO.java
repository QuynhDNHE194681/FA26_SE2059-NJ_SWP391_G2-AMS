package com.example.ams.dao;

import com.example.ams.entity.Assignment;
import com.example.ams.entity.AssignmentScope;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignmentScopeDAO extends BaseDAO {

    public void insertScope(AssignmentScope scope, Connection conn) throws SQLException {
        String sql = "INSERT INTO assignment_scopes " +
                "(assignment_id, group_id, student_id, scope_type, status, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, scope.getAssignmentId());
            if (scope.getGroupId() != null) {
                ps.setInt(2, scope.getGroupId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            if (scope.getStudentId() != null) {
                ps.setInt(3, scope.getStudentId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setString(4, scope.getScopeType());
            ps.setString(5, scope.getStatus() != null ? scope.getStatus() : "ACTIVE");
            ps.executeUpdate();
        }
    }

    public int insertIndividualScopes(int assignmentId, int classId, Connection conn) throws SQLException {
        String sql = "INSERT INTO assignment_scopes " +
                "(assignment_id, scope_type, student_id, status, created_at, updated_at) " +
                "SELECT ?, 'INDIVIDUAL', cs.user_id, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP " +
                "FROM class_students cs JOIN users u ON u.user_id = cs.user_id " +
                "WHERE cs.class_id = ? AND UPPER(cs.status) IN ('ACTIVE', 'ENROLLED') " +
                "AND UPPER(u.status) = 'ACTIVE' " +
                "AND NOT EXISTS (SELECT 1 FROM assignment_scopes old " +
                "WHERE old.assignment_id = ? AND old.student_id = cs.user_id)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            ps.setInt(2, classId);
            ps.setInt(3, assignmentId);
            return ps.executeUpdate();
        }
    }

    public List<AssignmentScope> findByAssignmentId(int assignmentId) throws SQLException {
        List<AssignmentScope> scopes = new ArrayList<>();
        String sql = "SELECT * FROM assignment_scopes WHERE assignment_id = ? AND scope_type <> 'CLASS'";
        try (Connection conn = getDbConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AssignmentScope scope = new AssignmentScope();
                    scope.setScopeId(rs.getInt("scope_id"));
                    scope.setAssignmentId(rs.getInt("assignment_id"));
                    int groupId = rs.getInt("group_id");
                    if (!rs.wasNull()) {
                        scope.setGroupId(groupId);
                    }
                    int studentId = rs.getInt("student_id");
                    if (!rs.wasNull()) {
                        scope.setStudentId(studentId);
                    }
                    scope.setScopeType(rs.getString("scope_type"));
                    scope.setStatus(rs.getString("status"));
                    scopes.add(scope);
                }
            }
        }
        return scopes;
    }

    /** HuyLQ update: Dong cac scope cua bai tap va ghi moc dong lan dau */
    public void closeScopesForAssignment(int assignmentId, Connection connection) throws SQLException {
        String sql = "UPDATE assignment_scopes SET status = 'CLOSED', " +
                "closed_at = COALESCE(closed_at, CURRENT_TIMESTAMP), updated_at = CURRENT_TIMESTAMP " +
                "WHERE assignment_id = ? AND UPPER(status) NOT IN ('CLOSED', 'COMPLETED')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, assignmentId);
            statement.executeUpdate();
        }
    }

    public void deleteByAssignmentId(int assignmentId, Connection conn) throws SQLException {
        // HuyLQ update: Chi thay phan giao bai cu khi doi doi tuong nhan bai va giu scope kien thuc chung
        // String sql = "DELETE FROM assignment_scopes WHERE assignment_id = ?";
        String sql = "DELETE FROM assignment_scopes WHERE assignment_id = ? AND scope_type <> 'CLASS'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            ps.executeUpdate();
        }
    }

    public List<Assignment> findAssignmentsByClassId(int classId) throws SQLException {
        List<Assignment> list = new ArrayList<>();
        String sql = "SELECT a.* FROM assignments a WHERE a.class_id = ? ORDER BY a.assignment_id DESC";
        try (Connection conn = getDbConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Assignment a = new Assignment();
                    a.setAssignmentId(rs.getInt("assignment_id"));
                    a.setTemplateId(rs.getInt("template_id"));
                    a.setTeacherId(rs.getInt("teacher_id"));
                    a.setTitle(rs.getString("title"));
                    a.setDescription(rs.getString("description"));
                    Timestamp sd = rs.getTimestamp("start_date");
                    if (sd != null) a.setStartDate(sd.toLocalDateTime());
                    Timestamp dl = rs.getTimestamp("due_date");
                    if (dl != null) a.setDueDate(dl.toLocalDateTime());
                    a.setStatus(rs.getString("status"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    /**
     * Lấy danh sách các bài tập được giao theo hình thức làm theo nhóm (Group Assignment) của lớp.
     * Loại bỏ các bài tập cá nhân (có scope_type = 'INDIVIDUAL').
     */
    public List<Assignment> findGroupAssignmentsByClassId(int classId) throws SQLException {
        List<Assignment> list = new ArrayList<>();
        String sql = "SELECT DISTINCT a.* FROM assignments a " +
                     "WHERE a.class_id = ? " +
                     "  AND NOT EXISTS ( " +
                     "      SELECT 1 FROM assignment_scopes sc " +
                     "      WHERE sc.assignment_id = a.assignment_id AND sc.scope_type = 'INDIVIDUAL' " +
                     "  ) " +
                     "ORDER BY a.assignment_id DESC";
        try (Connection conn = getDbConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Assignment a = new Assignment();
                    a.setAssignmentId(rs.getInt("assignment_id"));
                    a.setTemplateId(rs.getInt("template_id"));
                    a.setTeacherId(rs.getInt("teacher_id"));
                    a.setTitle(rs.getString("title"));
                    a.setDescription(rs.getString("description"));
                    Timestamp sd = rs.getTimestamp("start_date");
                    if (sd != null) a.setStartDate(sd.toLocalDateTime());
                    Timestamp dl = rs.getTimestamp("due_date");
                    if (dl != null) a.setDueDate(dl.toLocalDateTime());
                    a.setStatus(rs.getString("status"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    /**
     * Lấy danh sách các bài tập nhóm còn hạn (chưa hết hạn) của lớp để phục vụ chia nhóm.
     * Các bài tập đã hết hạn (due_date < CURRENT_TIMESTAMP hoặc CLOSED/COMPLETED) bị loại bỏ.
     */
    public List<Assignment> findActiveGroupAssignmentsByClassId(int classId) throws SQLException {
        List<Assignment> list = new ArrayList<>();
        String sql = "SELECT DISTINCT a.* FROM assignments a " +
                     "WHERE a.class_id = ? " +
                     "  AND NOT EXISTS ( " +
                     "      SELECT 1 FROM assignment_scopes sc " +
                     "      WHERE sc.assignment_id = a.assignment_id AND sc.scope_type = 'INDIVIDUAL' " +
                     "  ) " +
                     "  AND (a.due_date IS NULL OR a.due_date >= CURRENT_TIMESTAMP) " +
                     "  AND UPPER(COALESCE(a.status, '')) NOT IN ('COMPLETED', 'CLOSED') " +
                     "ORDER BY a.assignment_id DESC";
        try (Connection conn = getDbConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Assignment a = new Assignment();
                    a.setAssignmentId(rs.getInt("assignment_id"));
                    a.setTemplateId(rs.getInt("template_id"));
                    a.setTeacherId(rs.getInt("teacher_id"));
                    a.setTitle(rs.getString("title"));
                    a.setDescription(rs.getString("description"));
                    Timestamp sd = rs.getTimestamp("start_date");
                    if (sd != null) a.setStartDate(sd.toLocalDateTime());
                    Timestamp dl = rs.getTimestamp("due_date");
                    if (dl != null) a.setDueDate(dl.toLocalDateTime());
                    a.setStatus(rs.getString("status"));
                    list.add(a);
                }
            }
        }
        return list;
    }

    public void linkGroupToAssignment(int groupId, int classId, Integer assignmentId, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM assignment_scopes WHERE group_id = ? AND scope_type = 'GROUP'")) {
            ps.setInt(1, groupId);
            ps.executeUpdate();
        }
        if (assignmentId != null && assignmentId > 0) {
            String sql = "INSERT INTO assignment_scopes (assignment_id, group_id, scope_type, status, created_at, updated_at) " +
                    "VALUES (?, ?, 'GROUP', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, assignmentId);
                ps.setInt(2, groupId);
                ps.executeUpdate();
            }
        }
    }

    public void linkGroupToAssignment(int groupId, int classId, Integer assignmentId) throws SQLException {
        try (Connection conn = getDbConn()) {
            // Preserve the scope ID when the group is already linked to the same assignment.
            // Tasks and submissions can reference that scope.
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT assignment_id FROM assignment_scopes WHERE group_id = ?")) {
                check.setInt(1, groupId);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && assignmentId != null && rs.getInt(1) == assignmentId) {
                        if (rs.next()) {
                            throw new IllegalStateException("Group has multiple assignment scopes; resolve them before editing.");
                        }
                        return;
                    }
                }
            }
            conn.setAutoCommit(false);
            try {
                linkGroupToAssignment(groupId, classId, assignmentId, conn);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Map<Integer, String> getGroupAssignmentNameMap(int classId) throws SQLException {
        Map<Integer, String> map = new HashMap<>();
        String sql = "SELECT s.group_id, a.title FROM assignment_scopes s " +
                     "JOIN assignments a ON a.assignment_id = s.assignment_id " +
                     "WHERE a.class_id = ? AND s.group_id IS NOT NULL";
        try (Connection conn = getDbConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("group_id"), rs.getString("title"));
                }
            }
        }
        return map;
    }

    public Map<Integer, Integer> getGroupAssignmentIdMap(int classId) throws SQLException {
        Map<Integer, Integer> map = new HashMap<>();
        String sql = "SELECT s.group_id, s.assignment_id FROM assignment_scopes s " +
                     "JOIN assignments a ON a.assignment_id = s.assignment_id " +
                     "WHERE a.class_id = ? AND s.group_id IS NOT NULL";
        try (Connection conn = getDbConn();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("group_id"), rs.getInt("assignment_id"));
                }
            }
        }
        return map;
    }
}
