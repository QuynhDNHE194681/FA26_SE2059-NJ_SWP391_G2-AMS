package com.example.ams.dao;

import com.example.ams.dto.GroupMemberDTO;
import com.example.ams.dto.MyClassAssignmentDTO;
import com.example.ams.dto.SubmissionRowDTO;
import com.example.ams.entity.Assignment;
import com.example.ams.entity.Evaluation;
import com.example.ams.entity.Submission;
import com.example.ams.util.SubmissionRules;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn cho 3 màn: My Class Detail, Assignment Submission (sinh viên) và Submission Detail (giáo viên).
 * Schema mới: class_students.user_id, group_students.user_id, assignments.class_id, submissions (có score, feedback, result).
 */
public class SubmissionFlowDAO extends BaseDAO {

    /** Điều kiện sinh viên đang học lớp (cs) với trạng thái còn hiệu lực. */
    private static final String ACTIVE_ENROLLMENT = "cs.user_id = ? AND cs.status IN ('ACTIVE','ENROLLED')";

    /** Trạng thái ghi danh (class_students.status) của sinh viên trong lớp, hoặc null nếu chưa có dòng nào. */
    public String findEnrollmentStatus(int classId, int studentId) throws SQLException {
        String sql = "SELECT cs.status FROM class_students cs WHERE cs.class_id = ? AND cs.user_id = ?";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            p.setInt(2, studentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getString(1) : null;
            }
        }
    }

    public Integer findAssignmentClassId(int assignmentId) throws SQLException {
        String sql = "SELECT class_id FROM assignments WHERE assignment_id = ?";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, assignmentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getInt("class_id") : null;
            }
        }
    }

    /** Sinh viên có đang học lớp này không (ACTIVE hoặc ENROLLED; DROPPED/COMPLETED bị loại). */
    public boolean isActiveInClass(int classId, int studentId) throws SQLException {
        String sql = "SELECT 1 FROM class_students cs WHERE cs.class_id = ? AND " + ACTIVE_ENROLLMENT;
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            p.setInt(2, studentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }
        }
    }

    /** Tên nhóm của sinh viên trong lớp, hoặc null nếu chưa có nhóm. */
    public String findMyGroupName(int classId, int studentId) throws SQLException {
        String sql = "SELECT g.group_name FROM groups g "
                + "JOIN group_students gs ON gs.group_id = g.group_id "
                + "WHERE g.class_id = ? AND gs.user_id = ? AND UPPER(gs.status) = 'ACTIVE' "
                + "ORDER BY g.group_id LIMIT 1";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            p.setInt(2, studentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getString(1) : null;
            }
        }
    }

    /** Thành viên cùng nhóm với sinh viên trong lớp (gồm cả chính sinh viên). */
    public List<GroupMemberDTO> findMyGroupMembers(int classId, int studentId) throws SQLException {
        String sql = "SELECT u.full_name, u.username, u.user_id FROM group_students gs "
                + "JOIN users u ON u.user_id = gs.user_id "
                + "JOIN class_students cs ON cs.class_id = ? AND cs.user_id = gs.user_id "
                + "WHERE gs.group_id = (SELECT g.group_id FROM groups g "
                + "      JOIN group_students gs2 ON gs2.group_id = g.group_id "
                + "      WHERE g.class_id = ? AND gs2.user_id = ? AND UPPER(gs2.status) = 'ACTIVE' "
                + "      ORDER BY g.group_id LIMIT 1) "
                + "AND cs.status IN ('ACTIVE','ENROLLED') AND UPPER(gs.status) = 'ACTIVE' ORDER BY u.full_name";
        List<GroupMemberDTO> list = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            p.setInt(2, classId);
            p.setInt(3, studentId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    list.add(new GroupMemberDTO(r.getString("full_name"), r.getString("username"),
                            r.getInt("user_id") == studentId));
                }
            }
        }
        return list;
    }

    /** Nhóm của sinh viên CHỈ trong assignment này (không lấy nhóm đầu tiên của cả lớp). */
    public Integer findMyGroupIdForAssignment(int classId, int assignmentId, int studentId) throws SQLException {
        String sql = "SELECT sc.group_id FROM assignment_scopes sc "
                + "JOIN assignments a ON a.assignment_id = sc.assignment_id "
                + "JOIN groups g ON g.group_id = sc.group_id AND g.class_id = a.class_id "
                + "JOIN group_students gs ON gs.group_id = g.group_id "
                + "JOIN class_students cs ON cs.class_id = a.class_id AND cs.user_id = gs.user_id "
                + "WHERE a.class_id = ? AND a.assignment_id = ? AND sc.scope_type = 'GROUP' "
                + "AND gs.user_id = ? AND UPPER(gs.status) = 'ACTIVE' "
                + "AND cs.status IN ('ACTIVE','ENROLLED') "
                + "ORDER BY sc.scope_id LIMIT 1";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            p.setInt(2, assignmentId);
            p.setInt(3, studentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getInt(1) : null;
            }
        }
    }

    /** Lấy tên của group đúng theo group ID đã được kiểm tra qua assignment scope. */
    public String findGroupNameById(int groupId) throws SQLException {
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(
                "SELECT group_name FROM groups WHERE group_id = ?")) {
            p.setInt(1, groupId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getString(1) : null;
            }
        }
    }

    /** Danh sách các thành viên hiện tại thuộc group đã chọn; không lẫn group của assignment khác. */
    public List<GroupMemberDTO> findMembersByGroup(int classId, int groupId, int studentId) throws SQLException {
        String sql = "SELECT u.full_name, u.username, u.user_id FROM group_students gs "
                + "JOIN groups g ON g.group_id = gs.group_id "
                + "JOIN users u ON u.user_id = gs.user_id "
                + "JOIN class_students cs ON cs.user_id = gs.user_id AND cs.class_id = g.class_id "
                + "WHERE g.group_id = ? AND g.class_id = ? "
                + "AND UPPER(gs.status) = 'ACTIVE' AND cs.status IN ('ACTIVE','ENROLLED') "
                + "ORDER BY u.full_name, u.user_id";
        List<GroupMemberDTO> members = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, groupId);
            p.setInt(2, classId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    members.add(new GroupMemberDTO(r.getString("full_name"),
                            r.getString("username"), r.getInt("user_id") == studentId));
                }
            }
        }
        return members;
    }

    /** Lịch sử của một bài nộp nhóm, không phụ thuộc vào người đã bấm nộp. */
    public List<SubmissionRowDTO> findGroupHistoryRows(int assignmentId, int groupId) throws SQLException {
        String sql = "SELECT s.submission_id, COALESCE(s.student_id, s.submitter_id) AS student_id, "
                + "u.username, u.full_name, g.group_name, s.submitted_at, s.created_at, s.status "
                + "FROM submissions s "
                + "JOIN users u ON u.user_id = COALESCE(s.student_id, s.submitter_id) "
                + "JOIN groups g ON g.group_id = s.group_id "
                + "WHERE s.assignment_id = ? AND s.group_id = ? AND s.status <> 'DRAFT' "
                + "ORDER BY COALESCE(s.submitted_at, s.created_at) DESC, s.submission_id DESC";
        List<SubmissionRowDTO> list = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, assignmentId);
            p.setInt(2, groupId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    SubmissionRowDTO d = new SubmissionRowDTO();
                    d.setSubmissionId(r.getInt("submission_id"));
                    d.setStudentId(r.getInt("student_id"));
                    d.setStudentUsername(r.getString("username"));
                    d.setStudentName(r.getString("full_name"));
                    d.setGroupName(r.getString("group_name"));
                    Timestamp t = r.getTimestamp("submitted_at");
                    if (t == null) t = r.getTimestamp("created_at");
                    if (t != null) d.setSubmittedAt(t.toLocalDateTime());
                    d.setStatus(SubmissionRules.normalizeSubmissionStatus(r.getString("status")));
                    list.add(d);
                }
            }
        }
        return list;
    }

    /**
     * Bài tập hiển thị cho sinh viên trong lớp: bỏ DRAFT; bài Group-level chỉ hiện cho thành viên của nhóm đó.
     * Kèm bài nộp mới nhất (không tính DRAFT) của sinh viên hoặc nhóm của sinh viên.
     */
    public List<MyClassAssignmentDTO> findAssignmentsForClass(int classId, int studentId) throws SQLException {
        String sql = "SELECT a.assignment_id, a.title, a.start_date, a.due_date, a.status AS assignment_status, "
                + "  (SELECT sc.scope_type FROM assignment_scopes sc WHERE sc.assignment_id = a.assignment_id ORDER BY sc.scope_id LIMIT 1) AS scope_type, "
                + "  ls.submission_id, ls.status AS submission_status, ls.submitted_at "
                + "FROM assignments a "
                + "LEFT JOIN LATERAL (SELECT s.submission_id, s.status, s.submitted_at FROM submissions s "
                + "   WHERE s.assignment_id = a.assignment_id "
                + "     AND (s.student_id = ? OR s.submitter_id = ? OR (s.group_id IS NOT NULL AND s.group_id IN (SELECT gs.group_id FROM group_students gs WHERE gs.user_id = ? AND UPPER(gs.status) = 'ACTIVE'))) "
                + "     AND s.status <> 'DRAFT' "
                + "   ORDER BY COALESCE(s.submitted_at, s.created_at) DESC, s.submission_id DESC LIMIT 1) ls ON TRUE "
                + "WHERE a.class_id = ? AND a.status IN ('PUBLISHED','ACTIVE','CLOSED') "
                + "AND ( "
                + "  NOT EXISTS (SELECT 1 FROM assignment_scopes sc WHERE sc.assignment_id = a.assignment_id) "
                + "  OR EXISTS ( "
                + "    SELECT 1 FROM assignment_scopes sc "
                + "    WHERE sc.assignment_id = a.assignment_id "
                + "      AND ( "
                + "        (sc.scope_type = 'INDIVIDUAL' AND sc.student_id = ?) "
                + "        OR (sc.scope_type = 'GROUP' AND sc.group_id IN (SELECT gs2.group_id FROM group_students gs2 WHERE gs2.user_id = ? AND UPPER(gs2.status) = 'ACTIVE')) "
                + "      ) "
                + "  ) "
                + ") "
                + "ORDER BY a.due_date ASC, a.assignment_id ASC";
        List<MyClassAssignmentDTO> list = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, studentId);
            p.setInt(2, studentId);
            p.setInt(3, studentId);
            p.setInt(4, classId);
            p.setInt(5, studentId);
            p.setInt(6, studentId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    MyClassAssignmentDTO d = new MyClassAssignmentDTO();
                    d.setAssignmentId(r.getInt("assignment_id"));
                    d.setTitle(r.getString("title"));
                    Timestamp s = r.getTimestamp("start_date");
                    Timestamp due = r.getTimestamp("due_date");
                    if (s != null) d.setStartDate(s.toLocalDateTime());
                    if (due != null) d.setDueDate(due.toLocalDateTime());
                    d.setAssignmentStatus(r.getString("assignment_status"));
                    d.setScopeType(r.getString("scope_type"));
                    int sid = r.getInt("submission_id");
                    if (!r.wasNull()) d.setSubmissionId(sid);
                    d.setSubmissionStatus(r.getString("submission_status"));
                    Timestamp sa = r.getTimestamp("submitted_at");
                    if (sa != null) d.setSubmittedAt(sa.toLocalDateTime());
                    list.add(d);
                }
            }
        }
        return list;
    }

    /**
     * Bài tập mà sinh viên được phép xem/nộp.
     */
    public Assignment findAccessibleAssignment(int assignmentId, int studentId) throws SQLException {
        String sql = "SELECT a.* FROM assignments a "
                + "JOIN class_students cs ON cs.class_id = a.class_id AND cs.user_id = ? "
                + "AND cs.status IN ('ACTIVE','ENROLLED', 'COMPLETED') "
                + "WHERE a.assignment_id = ? AND a.status IN ('PUBLISHED','ACTIVE','CLOSED') "
                + "AND ( "
                + "  NOT EXISTS (SELECT 1 FROM assignment_scopes sc WHERE sc.assignment_id = a.assignment_id) "
                + "  OR EXISTS ( "
                + "    SELECT 1 FROM assignment_scopes sc "
                + "    WHERE sc.assignment_id = a.assignment_id "
                + "      AND ( "
                + "        (sc.scope_type = 'INDIVIDUAL' AND sc.student_id = ?) "
                + "        OR (sc.scope_type = 'GROUP' AND sc.group_id IN (SELECT gs.group_id FROM group_students gs WHERE gs.user_id = ? AND UPPER(gs.status) = 'ACTIVE')) "
                + "      ) "
                + "  ) "
                + ") LIMIT 1";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, studentId);
            p.setInt(2, assignmentId);
            p.setInt(3, studentId);
            p.setInt(4, studentId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                Assignment x = new Assignment();
                x.setAssignmentId(r.getInt("assignment_id"));
                x.setTemplateId(r.getInt("template_id"));
                x.setTeacherId(r.getInt("teacher_id"));
                x.setClassId(r.getInt("class_id"));
                x.setTitle(r.getString("title"));
                x.setDescription(r.getString("description"));
                Timestamp s = r.getTimestamp("start_date");
                Timestamp d = r.getTimestamp("due_date");
                if (s != null) x.setStartDate(s.toLocalDateTime());
                if (d != null) x.setDueDate(d.toLocalDateTime());
                x.setStatus(r.getString("status"));
                return x;
            }
        }
    }

    /** Nhóm nhận assignment của sinh viên, hoặc null nếu bài được giao riêng. */
    public Integer findTargetGroupId(int assignmentId, int studentId) throws SQLException {
        String sql = "SELECT sc.group_id FROM assignment_scopes sc " +
                "JOIN groups g ON g.group_id = sc.group_id " +
                "JOIN group_students gs ON gs.group_id = g.group_id AND gs.user_id = ? " +
                "AND UPPER(gs.status) = 'ACTIVE' " +
                "WHERE sc.assignment_id = ? AND sc.scope_type = 'GROUP' AND g.class_id = " +
                "(SELECT a.class_id FROM assignments a WHERE a.assignment_id = ?) " +
                "ORDER BY sc.scope_id LIMIT 1";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, studentId);
            p.setInt(2, assignmentId);
            p.setInt(3, assignmentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getInt("group_id") : null;
            }
        }
    }

    public boolean canStudentDownloadSubmission(int submissionId, int studentId) throws SQLException {
        String sql = "SELECT EXISTS (SELECT 1 FROM submissions s " +
                "JOIN assignments a ON a.assignment_id = s.assignment_id " +
                "JOIN class_students cs ON cs.class_id = a.class_id AND cs.user_id = ? " +
                "WHERE s.submission_id = ? AND UPPER(cs.status) IN ('ACTIVE', 'ENROLLED', 'COMPLETED') " +
                "AND ((s.group_id IS NOT NULL AND EXISTS (SELECT 1 FROM group_students gs " +
                "      WHERE gs.group_id = s.group_id AND gs.user_id = ? AND UPPER(gs.status) = 'ACTIVE')) " +
                "  OR (s.group_id IS NULL AND s.student_id = ?)))";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, studentId);
            p.setInt(2, submissionId);
            p.setInt(3, studentId);
            p.setInt(4, studentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() && r.getBoolean(1);
            }
        }
    }

    /** Các bài nộp (không DRAFT) của sinh viên cho bài tập, mới nhất trước. */
    public List<Submission> findHistory(int assignmentId, int studentId) throws SQLException {
        String sql = "SELECT * FROM submissions WHERE assignment_id = ? "
                + "AND (student_id = ? OR submitter_id = ? OR (group_id IS NOT NULL AND group_id IN (SELECT gs.group_id FROM group_students gs WHERE gs.user_id = ?))) "
                + "AND status <> 'DRAFT' "
                + "ORDER BY COALESCE(submitted_at, created_at) DESC, submission_id DESC";
        List<Submission> list = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, assignmentId);
            p.setInt(2, studentId);
            p.setInt(3, studentId);
            p.setInt(4, studentId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) list.add(map(r));
            }
        }
        return list;
    }

    /** Lịch sử nộp dạng dòng (kèm tên sinh viên) cho Submission Detail của giáo viên. */
    public List<SubmissionRowDTO> findHistoryRows(int assignmentId, int studentId) throws SQLException {
        String sql = "SELECT s.submission_id, COALESCE(s.student_id, s.submitter_id) AS student_id, "
                + "u.username, u.full_name, g.group_name, s.submitted_at, s.created_at, s.status "
                + "FROM submissions s JOIN users u ON u.user_id = COALESCE(s.student_id, s.submitter_id) "
                + "LEFT JOIN groups g ON g.group_id = s.group_id "
                + "WHERE s.assignment_id = ? AND s.student_id = ? "
                + "AND s.status <> 'DRAFT' "
                + "ORDER BY COALESCE(s.submitted_at, s.created_at) DESC, s.submission_id DESC";
        List<SubmissionRowDTO> list = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, assignmentId);
            p.setInt(2, studentId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    SubmissionRowDTO d = new SubmissionRowDTO();
                    d.setSubmissionId(r.getInt("submission_id"));
                    d.setStudentId(r.getInt("student_id"));
                    d.setStudentUsername(r.getString("username"));
                    d.setStudentName(r.getString("full_name"));
                    d.setGroupName(r.getString("group_name"));
                    Timestamp t = r.getTimestamp("submitted_at");
                    if (t == null) t = r.getTimestamp("created_at");
                    if (t != null) d.setSubmittedAt(t.toLocalDateTime());
                    d.setStatus(SubmissionRules.normalizeSubmissionStatus(r.getString("status")));
                    list.add(d);
                }
            }
        }
        return list;
    }

    public Submission findSubmissionById(int submissionId) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement("SELECT * FROM submissions WHERE submission_id = ?")) {
            p.setInt(1, submissionId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    /** Điểm và nhận xét mới nhất của một bài nộp, hoặc null nếu chưa chấm. */
    public Evaluation findLatestEvaluation(int submissionId) throws SQLException {
        String sql = "SELECT submission_id, teacher_id, score, feedback, result, evaluated_at, criteria_scores "
                + "FROM submissions WHERE submission_id = ? AND (score IS NOT NULL OR feedback IS NOT NULL OR evaluated_at IS NOT NULL)";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, submissionId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                Evaluation e = new Evaluation();
                e.setEvaluationId(r.getInt("submission_id"));
                e.setSubmissionId(r.getInt("submission_id"));
                e.setTeacherId(r.getInt("teacher_id"));
                e.setScore(r.getBigDecimal("score"));
                e.setFeedback(r.getString("feedback"));
                e.setResult(r.getString("result"));
                Timestamp t = r.getTimestamp("evaluated_at");
                if (t != null) e.setEvaluatedAt(t.toLocalDateTime());
                String cs = r.getString("criteria_scores");
                e.setCriteriaScores(cs);
                e.setCriteriaList(com.example.ams.util.RubricUtil.parseCriteriaScores(cs));
                return e;
            }
        }
    }

    /**
     * Ghi bài nộp mới. Trong cùng transaction kiểm tra lại bài nộp mới nhất chưa EVALUATED
     *
     * @return submission_id mới, hoặc -1 nếu bài đã được chấm
     */
    public int insertIfNotEvaluated(int assignmentId, int studentId, Integer groupId, String fileUrl, String link,
                                    String status, Timestamp submittedAt) throws SQLException {
        try (Connection c = getDbConn()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement lockAssignment = c.prepareStatement(
                        "SELECT assignment_id FROM assignments WHERE assignment_id = ? FOR UPDATE")) {
                    lockAssignment.setInt(1, assignmentId);
                    try (ResultSet locked = lockAssignment.executeQuery()) {
                        if (!locked.next()) {
                            c.rollback();
                            return 0;
                        }
                    }
                }
                try (PreparedStatement lock = c.prepareStatement(
                        "SELECT status FROM submissions WHERE assignment_id = ? AND " +
                                (groupId == null ? "(group_id IS NULL AND (student_id = ? OR submitter_id = ?))"
                                        : "group_id = ?") +
                                " AND status <> 'DRAFT' ORDER BY COALESCE(submitted_at, created_at) DESC, " +
                                "submission_id DESC LIMIT 1 FOR UPDATE")) {
                    lock.setInt(1, assignmentId);
                    lock.setInt(2, groupId == null ? studentId : groupId);
                    if (groupId == null) lock.setInt(3, studentId);
                    try (ResultSet r = lock.executeQuery()) {
                        if (r.next() && SubmissionRules.isEvaluatedStatus(r.getString(1))) {
                            c.rollback();
                            return -1;
                        }
                    }
                }
                int id;
                try (PreparedStatement ins = c.prepareStatement(
                        "INSERT INTO submissions (assignment_id, submitter_id, group_id, student_id, file_url, " +
                                "submission_link, submitted_at, status, created_at, updated_at) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())", Statement.RETURN_GENERATED_KEYS)) {
                    ins.setInt(1, assignmentId);
                    ins.setInt(2, studentId);
                    if (groupId == null) ins.setNull(3, Types.INTEGER);
                    else ins.setInt(3, groupId);
                    if (groupId == null) ins.setInt(4, studentId);
                    else ins.setNull(4, Types.INTEGER);
                    ins.setString(5, fileUrl);
                    ins.setString(6, link);
                    ins.setTimestamp(7, submittedAt);
                    ins.setString(8, status);
                    ins.executeUpdate();
                    try (ResultSet k = ins.getGeneratedKeys()) {
                        id = k.next() ? k.getInt(1) : 0;
                    }
                }
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private Submission map(ResultSet r) throws SQLException {
        Submission x = new Submission();
        x.setSubmissionId(r.getInt("submission_id"));
        x.setAssignmentId(r.getInt("assignment_id"));
        int studentId = r.getInt("student_id");
        if (!r.wasNull()) x.setStudentId(studentId);
        int groupId = r.getInt("group_id");
        if (!r.wasNull()) x.setGroupId(groupId);
        int submitterId = r.getInt("submitter_id");
        if (!r.wasNull()) x.setSubmitterId(submitterId);
        x.setFileUrl(r.getString("file_url"));
        x.setSubmissionLink(r.getString("submission_link"));
        Timestamp t = r.getTimestamp("submitted_at");
        if (t == null) t = r.getTimestamp("created_at");
        if (t != null) x.setSubmittedAt(t.toLocalDateTime());
        x.setStatus(SubmissionRules.normalizeSubmissionStatus(r.getString("status")));
        return x;
    }
}