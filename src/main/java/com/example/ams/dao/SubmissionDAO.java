package com.example.ams.dao;

import com.example.ams.dto.SubmissionRowDTO;
import com.example.ams.entity.Submission;
import com.example.ams.util.SubmissionRules;
import java.sql.*;
import java.util.*;

public class SubmissionDAO extends BaseDAO {

    public List<Submission> findByAssignment(int assignmentId) throws SQLException {
        String q = "SELECT * FROM submissions WHERE assignment_id=? ORDER BY submitted_at DESC";
        try (Connection c = getDbConn();
                PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, assignmentId);
            try (ResultSet r = p.executeQuery()) {
                List<Submission> l = new ArrayList<>();
                while (r.next()) {
                    l.add(map(r));
                }
                return l;
            }
        }
    }

    public Submission findById(int id) throws SQLException {
        try (Connection c = getDbConn();
                PreparedStatement p = c.prepareStatement(
                        "SELECT * FROM submissions WHERE submission_id=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    public void updateEvaluation(int submissionId, String status) throws SQLException {
        try (Connection c = getDbConn();
                PreparedStatement p = c.prepareStatement(
                        "UPDATE submissions SET status=? WHERE submission_id=?")) {
            p.setString(1, status);
            p.setInt(2, submissionId);
            p.executeUpdate();
        }
    }

    public List<SubmissionRowDTO> findRowsByAssignment(int assignmentId, String search, String status)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM ( "
                        + "SELECT DISTINCT ON (CASE WHEN s.group_id IS NOT NULL THEN 'G:' || s.group_id "
                        + "ELSE 'S:' || COALESCE(s.student_id, s.submitter_id) END) "
                        + "         s.submission_id, COALESCE(s.student_id, s.submitter_id) AS student_id, u.username, u.full_name, "
                        + "         g.group_name, s.submitted_at, "
                        + "CASE WHEN UPPER(s.status) = 'GRADED' THEN 'EVALUATED' ELSE s.status END AS status "
                        + "FROM submissions s JOIN users u ON u.user_id = COALESCE(s.student_id, s.submitter_id) "
                        + "LEFT JOIN groups g ON g.group_id = s.group_id "
                        + "WHERE s.assignment_id = ? AND s.status <> 'DRAFT' "
                        + "  ORDER BY CASE WHEN s.group_id IS NOT NULL THEN 'G:' || s.group_id "
                        + "ELSE 'S:' || COALESCE(s.student_id, s.submitter_id) END, "
                        + "COALESCE(s.submitted_at, s.created_at) DESC, s.submission_id DESC "
                        + ") lastest WHERE 1=1");

        boolean hasSearch = search != null && !search.trim().isEmpty();
        boolean pending = "PENDING".equals(status);
        boolean hasStatus = status != null && !status.trim().isEmpty() && !pending;

        if (hasSearch) {
            sql.append(" AND (LOWER(full_name) LIKE ? OR LOWER(username) LIKE ? OR LOWER(COALESCE(group_name, '')) LIKE ?)");
        }
        if (pending) {
            sql.append(" AND status IN ('SUBMITTED', 'SUBMITTED_LATE')");
        }
        if (hasStatus) {
            sql.append(" AND status = ?");
        }
        sql.append(" ORDER BY submitted_at DESC");

        List<SubmissionRowDTO> list = new ArrayList<>();
        try (Connection c = getDbConn();
                PreparedStatement p = c.prepareStatement(sql.toString())) {
            int i = 1;
            p.setInt(i++, assignmentId);
            if (hasSearch) {
                String like = "%" + search.trim().toLowerCase() + "%";
                p.setString(i++, like);
                p.setString(i++, like);
                p.setString(i++, like);
            }
            if (hasStatus) {
                p.setString(i++, status.trim());
            }
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    SubmissionRowDTO d = new SubmissionRowDTO();
                    d.setSubmissionId(r.getInt("submission_id"));
                    d.setStudentId(r.getInt("student_id"));
                    d.setStudentUsername(r.getString("username"));
                    d.setStudentName(r.getString("full_name"));
                    d.setGroupName(r.getString("group_name"));
                    Timestamp t = r.getTimestamp("submitted_at");
                    if (t != null) {
                        d.setSubmittedAt(t.toLocalDateTime());
                        d.setStatus(r.getString("status"));
                        list.add(d);
                    }
                }
            }
            return list;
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
        if (t != null) {
            x.setSubmittedAt(t.toLocalDateTime());
        }
        x.setStatus(SubmissionRules.normalizeSubmissionStatus(r.getString("status")));
        return x;
    }
}
