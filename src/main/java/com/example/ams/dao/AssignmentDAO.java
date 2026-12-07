package com.example.ams.dao;

import com.example.ams.entity.Assignment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO extends BaseDAO {
    public Connection getConnection() throws SQLException {
        return getDbConn();
    }
    public Assignment findById(int id) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(
                     "SELECT a.*, c.class_code, c.class_name FROM assignments a " +
                             "JOIN classes c ON c.class_id = a.class_id WHERE a.assignment_id = ?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;

                Assignment x = new Assignment();
                x.setAssignmentId(r.getInt("assignment_id"));
                x.setTemplateId(r.getInt("template_id"));
                x.setClassId(r.getInt("class_id"));
                x.setTeacherId(r.getInt("teacher_id"));
                x.setTitle(r.getString("title"));
                x.setDescription(r.getString("description"));
                Timestamp a = r.getTimestamp("start_date"), b = r.getTimestamp("due_date");
                if (a != null) x.setStartDate(a.toLocalDateTime());
                if (b != null) x.setDueDate(b.toLocalDateTime());
                x.setStatus(r.getString("status"));

                return map(r);

            }
        }
    }

    public int countByTeacher(int teacherId) {
        String sql = "SELECT COUNT(*) FROM assignments WHERE teacher_id = ?";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, teacherId);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) return r.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // --- BỔ SUNG CHO PHẦN NTK ---
    public List<Assignment> findByTeacher(int teacherId, String search, String status) throws SQLException {
        return findByTeacher(teacherId, search, status, null);
    }

    public List<Assignment> findByTeacher(int teacherId, String search, String status, Integer classId) throws SQLException {
        return findByTeacher(teacherId, search, status, classId, null);
    }

    public List<Assignment> findByTeacher(int teacherId, String search, String status, Integer classId,
                                          Integer templateId) throws SQLException {
        List<Assignment> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT a.*, c.class_code, c.class_name FROM assignments a " +
                        "JOIN classes c ON c.class_id = a.class_id WHERE a.teacher_id = ?");

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND LOWER(a.title) LIKE ?");
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND UPPER(a.status) = ?");
        }
        if (classId != null && classId > 0) {
            sql.append(" AND a.class_id = ?");
        }
        if (templateId != null && templateId > 0) {
            sql.append(" AND a.template_id = ?");
        }
        sql.append(" ORDER BY a.created_at DESC");

        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql.toString())) {
            int paramIndex = 1;
            p.setInt(paramIndex++, teacherId);

            if (search != null && !search.trim().isEmpty()) {
                p.setString(paramIndex++, "%" + search.trim().toLowerCase() + "%");
            }
            if (status != null && !status.trim().isEmpty()) {
                p.setString(paramIndex++, status.trim().toUpperCase());
            }
            if (classId != null && classId > 0) {
                p.setInt(paramIndex++, classId);
            }
            if (templateId != null && templateId > 0) {
                p.setInt(paramIndex++, templateId);
            }

            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {

                    Assignment x = new Assignment();
                    x.setAssignmentId(r.getInt("assignment_id"));
                    x.setTemplateId(r.getInt("template_id"));
                    x.setClassId(r.getInt("class_id"));
                    x.setTeacherId(r.getInt("teacher_id"));
                    x.setTitle(r.getString("title"));
                    x.setDescription(r.getString("description"));
                    Timestamp a = r.getTimestamp("start_date"), b = r.getTimestamp("due_date");
                    if (a != null) x.setStartDate(a.toLocalDateTime());
                    if (b != null) x.setDueDate(b.toLocalDateTime());
                    x.setStatus(r.getString("status"));


                    list.add(map(r));
                }
            }
        }
        return list;
    }

    public int saveOrUpdate(Assignment a, Connection c) throws SQLException {
        if (a.getAssignmentId() != null && a.getAssignmentId() > 0) {
            String sql = "UPDATE assignments SET class_id = ?, template_id = ?, title = ?, description = ?, " +
                    "start_date = ?, due_date = ?, status = ?, updated_at = NOW() " +
                    "WHERE assignment_id = ? AND teacher_id = ? AND UPPER(status) NOT IN ('CLOSED', 'COMPLETED')";
            try (
                 PreparedStatement p = c.prepareStatement(sql)) {
                p.setInt(1, a.getClassId());
                p.setInt(2, a.getTemplateId());
                p.setString(3, a.getTitle());
                p.setString(4, a.getDescription());
                p.setTimestamp(5, Timestamp.valueOf(a.getStartDate()));
                p.setTimestamp(6, Timestamp.valueOf(a.getDueDate()));
                p.setString(7, a.getStatus());
                p.setInt(8, a.getAssignmentId());
                p.setInt(9, a.getTeacherId());

                return p.executeUpdate() == 1 ? a.getAssignmentId() : 0;
            }
        } else {
            String sql = "INSERT INTO assignments (class_id, template_id, teacher_id, title, description, start_date, due_date, status, created_at, updated_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
            try (
                 PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                p.setInt(1, a.getClassId());
                p.setInt(2, a.getTemplateId());
                p.setInt(3, a.getTeacherId());
                p.setString(4, a.getTitle());
                p.setString(5, a.getDescription());
                p.setTimestamp(6, Timestamp.valueOf(a.getStartDate()));
                p.setTimestamp(7, Timestamp.valueOf(a.getDueDate()));
                p.setString(8, a.getStatus());
                p.executeUpdate();

                try (ResultSet rs = p.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }
        return 0;
    }

    /** HuyLQ update: Dong bai tap dang mo cua dung giang vien phu trach */
    public boolean closePublishedAssignment(int assignmentId, int teacherId, Connection connection) throws SQLException {
        String sql = "UPDATE assignments SET status = 'CLOSED', updated_at = CURRENT_TIMESTAMP " +
                "WHERE assignment_id = ? AND teacher_id = ? AND UPPER(status) IN ('PUBLISHED', 'ACTIVE')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, assignmentId);
            statement.setInt(2, teacherId);
            return statement.executeUpdate() == 1;
        }
    }

    private Assignment map(ResultSet r) throws SQLException {
        Assignment x = new Assignment();
        x.setAssignmentId(r.getInt("assignment_id"));
        x.setClassId(r.getInt("class_id"));
        x.setTemplateId(r.getInt("template_id"));
        x.setTeacherId(r.getInt("teacher_id"));
        x.setClassCode(r.getString("class_code"));
        x.setClassName(r.getString("class_name"));
        x.setTitle(r.getString("title"));
        x.setDescription(r.getString("description"));
        Timestamp start = r.getTimestamp("start_date");
        Timestamp due = r.getTimestamp("due_date");
        if (start != null) x.setStartDate(start.toLocalDateTime());
        if (due != null) x.setDueDate(due.toLocalDateTime());
        x.setStatus(r.getString("status"));
        return x;
    }

    public boolean hasTasks(int assignmentId, Connection c) throws SQLException {
        String sql = "SELECT EXISTS (SELECT 1 FROM tasks t " +
                "WHERE t.assignment_id = ?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, assignmentId);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }

    public boolean hasSubmissions (int assignmentId, Connection c) throws SQLException {
        String sql = "SELECT EXISTS (SELECT 1 FROM submissions WHERE assignment_id = ?) ";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, assignmentId);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }

    // Kiểm tra assignment có timelog nào không trước khi cho phép xóa assignment.
    public boolean hasTimeLogs (int assignmentId, Connection c) throws SQLException {
        String sql = "SELECT EXISTS (" +
                "SELECT 1 FROM tasks t " +
                "JOIN time_logs tl ON  tl.task_id = t.task_id " +
                "WHERE t.assignment_id = ?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, assignmentId);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }

    public int deleteById(int assignmentId, int teacherId, Connection c) throws SQLException {
        String sql = "DELETE FROM assignments WHERE assignment_id = ? and teacher_id = ?";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, assignmentId);
            p.setInt(2, teacherId);
            return p.executeUpdate();
        }
    }
}
