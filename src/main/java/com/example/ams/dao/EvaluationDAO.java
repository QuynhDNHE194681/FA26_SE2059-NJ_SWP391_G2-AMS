package com.example.ams.dao;

import com.example.ams.entity.Evaluation;
import com.example.ams.util.RubricUtil;
import java.sql.*;

public class EvaluationDAO extends BaseDAO {

    public Evaluation findBySubmission(int submissionId) throws SQLException {
        String sql = "SELECT submission_id, teacher_id, score, feedback, result, evaluated_at, criteria_scores "
                + "FROM submissions WHERE submission_id = ? AND (score IS NOT NULL OR feedback IS NOT NULL OR evaluated_at IS NOT NULL)";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, submissionId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    public int save(Evaluation x) throws SQLException {
        String q = "UPDATE submissions SET "
                + "teacher_id = ?, score = ?, feedback = ?, result = ?, status = 'EVALUATED', "
                + "criteria_scores = ?, evaluated_at = NOW() "
                + "WHERE submission_id = ? RETURNING submission_id";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, x.getTeacherId());
            p.setBigDecimal(2, x.getScore());
            p.setString(3, x.getFeedback());
            p.setString(4, x.getResult());
            p.setString(5, x.getCriteriaScores());
            p.setInt(6, x.getSubmissionId());
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getInt(1) : 0;
            }
        }
    }

    private Evaluation map(ResultSet r) throws SQLException {
        Evaluation x = new Evaluation();
        x.setEvaluationId(r.getInt("submission_id"));
        x.setSubmissionId(r.getInt("submission_id"));
        x.setTeacherId(r.getInt("teacher_id"));
        x.setScore(r.getBigDecimal("score"));
        x.setFeedback(r.getString("feedback"));
        x.setResult(r.getString("result"));
        Timestamp t = r.getTimestamp("evaluated_at");
        if (t != null) x.setEvaluatedAt(t.toLocalDateTime());
        String cs = r.getString("criteria_scores");
        x.setCriteriaScores(cs);
        x.setCriteriaList(RubricUtil.parseCriteriaScores(cs));
        return x;
    }
}
