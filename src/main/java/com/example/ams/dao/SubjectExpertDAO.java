package com.example.ams.dao;

import com.example.ams.entity.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Admin assignment of subjects to active Expert accounts. */
public class SubjectExpertDAO extends BaseDAO {
    /** Remove only this subject membership; templates and other assignments are preserved. */
    public boolean revokeExpert(int subjectId, int expertId) throws SQLException {
        String sql = "DELETE FROM subject_experts se WHERE se.subject_id=? AND se.user_id=? "
                + "AND EXISTS (SELECT 1 FROM settings s WHERE s.setting_id=se.subject_id AND s.type='SUBJECT')";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, subjectId);
            statement.setInt(2, expertId);
            return statement.executeUpdate() == 1;
        }
    }

    public List<User> findAvailableExperts(int subjectId) throws SQLException {
        return findExperts(subjectId, false);
    }

    public List<User> findAssignedExperts(int subjectId) throws SQLException {
        return findExperts(subjectId, true);
    }

    private List<User> findExperts(int subjectId, boolean assigned) throws SQLException {
        String sql = "SELECT u.user_id,u.full_name,u.username,u.email,u.status FROM users u "
                + (assigned ? "JOIN subject_experts se ON se.user_id=u.user_id WHERE se.subject_id=? "
                : "JOIN settings r ON r.setting_id=u.role_id WHERE r.type='ROLE' AND r.code='EXPERT' "
                + "AND u.status='ACTIVE' AND NOT EXISTS (SELECT 1 FROM subject_experts se "
                + "WHERE se.user_id=u.user_id AND se.subject_id=?) ")
                + "ORDER BY u.full_name,u.username";
        List<User> experts = new ArrayList<>();
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, subjectId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    User user = new User();
                    user.setId(rows.getInt("user_id"));
                    user.setFullName(rows.getString("full_name"));
                    user.setUsername(rows.getString("username"));
                    user.setEmail(rows.getString("email"));
                    user.setStatus(rows.getString("status"));
                    experts.add(user);
                }
            }
        }
        return experts;
    }

    /** Validate again while saving; duplicate submissions keep the same assignment. */
    public boolean assignExpert(int subjectId, int expertId) throws SQLException {
        try (Connection connection = getDbConn()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement subject = connection.prepareStatement(
                        "SELECT setting_id FROM settings WHERE setting_id=? AND type='SUBJECT' FOR SHARE")) {
                    subject.setInt(1, subjectId);
                    try (ResultSet rows = subject.executeQuery()) {
                        if (!rows.next()) { connection.rollback(); return false; }
                    }
                }
                try (PreparedStatement expert = connection.prepareStatement(
                        "SELECT u.user_id FROM users u JOIN settings r ON r.setting_id=u.role_id "
                        + "WHERE u.user_id=? AND u.status='ACTIVE' AND r.type='ROLE' AND r.code='EXPERT' FOR SHARE OF u,r")) {
                    expert.setInt(1, expertId);
                    try (ResultSet rows = expert.executeQuery()) {
                        if (!rows.next()) { connection.rollback(); return false; }
                    }
                }
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO subject_experts(subject_id,user_id) VALUES (?,?) "
                        + "ON CONFLICT(subject_id,user_id) DO NOTHING")) {
                    insert.setInt(1, subjectId);
                    insert.setInt(2, expertId);
                    insert.executeUpdate();
                }
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        }
    }
}
