package com.example.ams.dao;

import java.sql.*;
import java.util.*;

/** HuyLQ update: Doc mon duoc chap nhan va tao template bang PreparedStatement */
public class ExpertTemplateCreateDAO extends BaseDAO {

    /** HuyLQ update: Chi hien mon hoat dong Expert da nhan quan ly */
    public List<Map<String, Object>> subjects(int expertId) throws SQLException {
        List<Map<String, Object>> subjects = new ArrayList<>();
        try (
            Connection c = getDbConn();
            PreparedStatement p = c.prepareStatement(
                "SELECT s.setting_id,s.code,s.name FROM settings s JOIN subject_experts se ON se.subject_id=s.setting_id WHERE se.user_id=? AND se.acceptance_status='ACCEPTED' AND s.type='SUBJECT' AND s.status='ACTIVE' ORDER BY s.code"
            )
        ) {
            p.setInt(1, expertId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next())
                    subjects.add(Map.of("id", r.getInt(1), "code", r.getString(2), "name", r.getString(3)));
            }
        }
        return subjects;
    }

    /** HuyLQ update: Kiem tra quyen mon ngay trong lenh insert de chan ID gia mao */
    public int create(
        int expertId,
        int subjectId,
        String name,
        String description,
        String rubric,
        String status
    ) throws SQLException {
        String sql =
            "INSERT INTO assignment_templates(subject_id,template_name,description,rubric,status) SELECT s.setting_id,?,?,?,? FROM settings s JOIN subject_experts se ON se.subject_id=s.setting_id WHERE s.setting_id=? AND s.type='SUBJECT' AND s.status='ACTIVE' AND se.user_id=? AND se.acceptance_status='ACCEPTED' RETURNING template_id";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, name);
            p.setString(2, description);
            p.setString(3, rubric);
            p.setString(4, status);
            p.setInt(5, subjectId);
            p.setInt(6, expertId);
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) return r.getInt(1);
            }
        }
        throw new IllegalArgumentException("Select an active subject assigned to and accepted by your account.");
    }
}
