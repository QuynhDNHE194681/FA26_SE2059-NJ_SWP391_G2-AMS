package com.example.ams.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Đọc dữ liệu cần để báo email khi bài nộp đã được chấm (UC18). */
public class EvaluationNotificationDAO extends BaseDAO {

    /** Nội dung bài đã chấm. */
    public record Evaluated(int submissionId, String assignmentTitle, String classCode, Double score,
                            String result, String feedback, Integer studentId, Integer groupId) {
    }

    public Evaluated findEvaluated(int submissionId) throws SQLException {
        String sql = "SELECT s.submission_id, a.title, c.class_code, s.score, s.result, s.feedback, s.student_id, s.group_id, s.status "
                + "FROM submissions s JOIN assignments a ON a.assignment_id = s.assignment_id "
                + "JOIN classes c ON c.class_id = a.class_id WHERE s.submission_id = ?";
        try (Connection c = getDbConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, submissionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !"EVALUATED".equalsIgnoreCase(rs.getString(9))) return null;
                double score = rs.getDouble(4);
                Double scoreObj = rs.wasNull() ? null : score;
                int stu = rs.getInt(7);
                Integer stuObj = rs.wasNull() ? null : stu;
                int grp = rs.getInt(8);
                Integer grpObj = rs.wasNull() ? null : grp;
                return new Evaluated(rs.getInt(1), rs.getString(2), rs.getString(3), scoreObj,
                        rs.getString(5), rs.getString(6), stuObj, grpObj);
            }
        }
    }

    /** Email người nhận: sinh viên (bài cá nhân) hoặc các thành viên đang ACTIVE của nhóm (bài nhóm). */
    public List<String> findRecipientEmails(Integer studentId, Integer groupId) throws SQLException {
        List<String> emails = new ArrayList<>();
        String sql;
        int id;
        if (groupId != null) {
            sql = "SELECT u.email FROM group_students gs JOIN users u ON u.user_id = gs.user_id "
                    + "WHERE gs.group_id = ? AND gs.status IN ('ACTIVE','ENROLLED')";
            id = groupId;
        } else if (studentId != null) {
            sql = "SELECT email FROM users WHERE user_id = ?";
            id = studentId;
        } else {
            return emails;
        }
        try (Connection c = getDbConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String e = rs.getString(1);
                    if (e != null && !e.isBlank()) emails.add(e.trim());
                }
            }
        }
        return emails;
    }
}

