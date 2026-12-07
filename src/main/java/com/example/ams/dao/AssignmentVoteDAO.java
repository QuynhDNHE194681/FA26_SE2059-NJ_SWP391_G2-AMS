package com.example.ams.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Truy cập bảng assignment_votes và các cột vote_* của assignments (UC19). */
public class AssignmentVoteDAO extends BaseDAO {

    /** Một đề tài có thể vote trong lớp (kèm số phiếu). */
    public record Option(int assignmentId, String title, String description, LocalDateTime dueDate,
                         String status, boolean voteEnabled, LocalDateTime voteDeadline, int voteCount) {
        public int getAssignmentId() { return assignmentId; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public LocalDateTime getDueDate() { return dueDate; }
        public String getStatus() { return status; }
        public boolean isVoteEnabled() { return voteEnabled; }
        public LocalDateTime getVoteDeadline() { return voteDeadline; }
        public int getVoteCount() { return voteCount; }
    }

    /** Một phiếu bầu (dùng cho teacher xem ai vote gì). */
    public record VoteRow(int assignmentId, int studentId, String fullName, String username, LocalDateTime votedAt) {
        public int getAssignmentId() { return assignmentId; }
        public int getStudentId() { return studentId; }
        public String getFullName() { return fullName; }
        public String getUsername() { return username; }
        public LocalDateTime getVotedAt() { return votedAt; }
    }

    /** Lớp của giáo viên (cho màn chọn lớp). */
    public record ClassRow(int classId, String classCode, String className) {
        public int getClassId() { return classId; }
        public String getClassCode() { return classCode; }
        public String getClassName() { return className; }
    }

    private static LocalDateTime ldt(Timestamp t) {
        return t == null ? null : t.toLocalDateTime();
    }

    public List<ClassRow> findClassesByTeacher(int teacherId) throws SQLException {
        String sql = "SELECT DISTINCT c.class_id, c.class_code, c.class_name FROM classes c "
                + "JOIN class_subjects cs ON cs.class_id = c.class_id WHERE cs.teacher_id = ? ORDER BY c.class_code";
        List<ClassRow> rows = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ClassRow(rs.getInt(1), rs.getString(2), rs.getString(3)));
                }
            }
        }
        return rows;
    }

    public ClassRow findClass(int classId) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement ps = c.prepareStatement("SELECT class_id, class_code, class_name FROM classes WHERE class_id = ?")) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new ClassRow(rs.getInt(1), rs.getString(2), rs.getString(3)) : null;
            }
        }
    }

    public boolean isTeacherOfClass(int teacherId, int classId) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM class_subjects WHERE class_id = ? AND teacher_id = ?")) {
            ps.setInt(1, classId);
            ps.setInt(2, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Trạng thái học của sinh viên trong lớp (null nếu không thuộc lớp). */
    public String findEnrollmentStatus(int classId, int userId) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement ps = c.prepareStatement("SELECT status FROM class_students WHERE class_id = ? AND user_id = ?")) {
            ps.setInt(1, classId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /**
     * Danh sách assignment của lớp kèm số phiếu.
     * onlyVotable = true: chỉ assignment bật vote và đã PUBLISHED/ACTIVE (màn sinh viên).
     */
    public List<Option> findOptions(int classId, boolean onlyVotable) throws SQLException {
        String sql = "SELECT a.assignment_id, a.title, a.description, a.due_date, a.status, a.vote_enabled, a.vote_deadline, "
                + "(SELECT COUNT(*) FROM assignment_votes v WHERE v.assignment_id = a.assignment_id) AS cnt "
                + "FROM assignments a WHERE a.class_id = ? "
                + (onlyVotable ? "AND a.vote_enabled = TRUE AND a.status IN ('PUBLISHED','ACTIVE') " : "")
                + "ORDER BY a.assignment_id";
        List<Option> rows = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Option(rs.getInt(1), rs.getString(2), rs.getString(3), ldt(rs.getTimestamp(4)),
                            rs.getString(5), rs.getBoolean(6), ldt(rs.getTimestamp(7)), rs.getInt(8)));
                }
            }
        }
        return rows;
    }

    /** assignment_id mà sinh viên đang vote trong lớp (null nếu chưa vote). */
    public Integer findVotedAssignment(int classId, int studentId) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement ps = c.prepareStatement("SELECT assignment_id FROM assignment_votes WHERE class_id = ? AND student_id = ?")) {
            ps.setInt(1, classId);
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    /** Tạo mới hoặc đổi phiếu (1 phiếu / sinh viên / lớp). */
    public void upsertVote(int classId, int assignmentId, int studentId) throws SQLException {
        String sql = "INSERT INTO assignment_votes (class_id, assignment_id, student_id, voted_at) VALUES (?,?,?,CURRENT_TIMESTAMP) "
                + "ON CONFLICT (class_id, student_id) DO UPDATE SET assignment_id = EXCLUDED.assignment_id, voted_at = CURRENT_TIMESTAMP";
        try (Connection c = getDbConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ps.setInt(2, assignmentId);
            ps.setInt(3, studentId);
            ps.executeUpdate();
        }
    }

    public List<VoteRow> findVotes(int classId) throws SQLException {
        String sql = "SELECT v.assignment_id, u.user_id, u.full_name, u.username, v.voted_at FROM assignment_votes v "
                + "JOIN users u ON u.user_id = v.student_id WHERE v.class_id = ? ORDER BY v.voted_at";
        List<VoteRow> rows = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new VoteRow(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), ldt(rs.getTimestamp(5))));
                }
            }
        }
        return rows;
    }

    /**
     * Teacher lưu cấu hình vote: các assignment trong lớp có id nằm trong enabledIds sẽ bật vote
     * với hạn deadline, các assignment còn lại tắt vote. Chạy trong 1 transaction.
     */
    public void saveSettings(int classId, List<Integer> enabledIds, LocalDateTime deadline) throws SQLException {
        try (Connection c = getDbConn()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement off = c.prepareStatement(
                        "UPDATE assignments SET vote_enabled = FALSE, vote_deadline = NULL, updated_at = CURRENT_TIMESTAMP WHERE class_id = ?")) {
                    off.setInt(1, classId);
                    off.executeUpdate();
                }
                try (PreparedStatement on = c.prepareStatement(
                        "UPDATE assignments SET vote_enabled = TRUE, vote_deadline = ?, updated_at = CURRENT_TIMESTAMP "
                                + "WHERE assignment_id = ? AND class_id = ?")) {
                    for (Integer id : enabledIds) {
                        on.setTimestamp(1, deadline == null ? null : Timestamp.valueOf(deadline));
                        on.setInt(2, id);
                        on.setInt(3, classId);
                        on.addBatch();
                    }
                    on.executeBatch();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}

