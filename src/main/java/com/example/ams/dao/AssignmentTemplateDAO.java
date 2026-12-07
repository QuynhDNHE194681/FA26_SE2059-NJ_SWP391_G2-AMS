package com.example.ams.dao;

import com.example.ams.entity.AssignmentTemplate;

import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class AssignmentTemplateDAO extends BaseDAO {

    public List<AssignmentTemplate> findAvailableForClass(int classId, int teacherId) throws SQLException {
        String sql = "SELECT DISTINCT t.template_id, t.template_name, t.description, t.rubric, t.status " +
                "FROM assignment_templates t " +
                "JOIN class_subjects cs ON cs.subject_id = t.subject_id " +
                "WHERE cs.class_id = ? AND cs.teacher_id = ? AND UPPER(t.status) = 'ACTIVE' " +
                "ORDER BY t.template_name";
        List<AssignmentTemplate> templates = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, classId);
            p.setInt(2, teacherId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    AssignmentTemplate template = new AssignmentTemplate();
                    template.setTemplateId(r.getInt("template_id"));
                    template.setTemplateName(r.getString("template_name"));
                    template.setDescription(r.getString("description"));
                    template.setRubric(r.getString("rubric"));
                    template.setStatus(r.getString("status"));
                    templates.add(template);
                }
            }
        }
        return templates;
    }

    public List<AssignmentTemplate> findAvailableForTeacher(int teacherId) throws SQLException {
        String sql = "SELECT DISTINCT t.template_id, t.template_name, t.description, t.rubric, t.status "
                + "FROM assignment_templates t "
                + "JOIN class_subjects cs ON cs.subject_id = t.subject_id "
                + "WHERE cs.teacher_id = ? AND UPPER(t.status) = 'ACTIVE' "
                + "ORDER BY t.template_name";
        List<AssignmentTemplate> templates = new ArrayList<>();
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, teacherId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    AssignmentTemplate template = new AssignmentTemplate();
                    template.setTemplateId(r.getInt("template_id"));
                    template.setTemplateName(r.getString("template_name"));
                    template.setDescription(r.getString("description"));
                    template.setRubric(r.getString("rubric"));
                    template.setStatus(r.getString("status"));
                    templates.add(template);
                }
            }
        }
        return templates;
    }

    public boolean isAvailableForClass(int templateId, int classId, int teacherId) throws SQLException {
        String sql = "SELECT EXISTS (SELECT 1 FROM assignment_templates t " +
                "JOIN class_subjects cs ON cs.subject_id = t.subject_id " +
                "WHERE t.template_id = ? AND cs.class_id = ? AND cs.teacher_id = ? " +
                "AND UPPER(t.status) = 'ACTIVE')";
        try (Connection c = getDbConn(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, templateId);
            p.setInt(2, classId);
            p.setInt(3, teacherId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() && r.getBoolean(1);
            }
        }
    }

    public String findRubricByAssignment(int assignmentId) throws SQLException {
        String q = "SELECT t.rubric FROM assignment_templates t "
                + "JOIN assignments a ON a.template_id=t.template_id "
                + "WHERE a.assignment_id=?";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, assignmentId);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getString(1) : null;
            }
        }
    }
}
