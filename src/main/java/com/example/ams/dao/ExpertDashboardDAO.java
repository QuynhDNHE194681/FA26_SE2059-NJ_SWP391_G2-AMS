package com.example.ams.dao;

import com.example.ams.dto.ExpertDashboardSnapshot;
import com.example.ams.dto.ExpertSemesterDTO;
import com.example.ams.dto.ExpertSubjectDTO;
import com.example.ams.dto.ExpertTemplateDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Doc du lieu Expert theo schema hien tai: settings, class_subjects va subject_experts
public class ExpertDashboardDAO extends BaseDAO {

    // author: HuyLQ
    public List<ExpertSemesterDTO> findSemesters() throws SQLException {
        List<ExpertSemesterDTO> semesters = new ArrayList<>();
        String sql =
            "SELECT setting_id AS semester_id,name,start_date,end_date FROM settings " +
            "WHERE type='SEMESTER' ORDER BY start_date DESC,setting_id DESC";
        try (
            Connection connection = getDbConn();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                semesters.add(
                    new ExpertSemesterDTO(
                        result.getInt("semester_id"),
                        result.getString("name"),
                        result.getDate("start_date").toLocalDate(),
                        result.getDate("end_date").toLocalDate()
                    )
                );
            }
        }
        return semesters;
    }

    // Doc so lieu va bang trong mot anh chup du lieu de tranh lech khi co cap nhat dong thoi
    // author: HuyLQ
    public ExpertDashboardSnapshot loadSnapshot(int expertId, int semesterId) throws SQLException {
        try (Connection connection = getDbConn()) {
            connection.setReadOnly(true);
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            connection.setAutoCommit(false);
            try {
                List<ExpertSubjectDTO> subjects = loadSubjects(connection, expertId, semesterId);
                List<ExpertTemplateDTO> templates = loadTemplates(connection, expertId, semesterId);
                connection.commit();
                return new ExpertDashboardSnapshot(subjects, templates);
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            }
        }
    }

    // author: HuyLQ
    private List<ExpertSubjectDTO> loadSubjects(
        Connection connection,
        int expertId,
        int semesterId
    ) throws SQLException {
        // Mon nam trong settings; lop lien ket voi mon qua class_subjects
        // Template thuoc mon, nen cac Expert cung duoc phan cong mon do dung chung template
        String sql =
            "SELECT s.setting_id AS subject_id,s.code AS subject_code,s.name AS subject_name, " +
            "ARRAY(SELECT c.class_id FROM classes c JOIN class_subjects cs ON cs.class_id=c.class_id " +
            "WHERE cs.subject_id=s.setting_id AND c.semester_id=? ORDER BY c.class_id) AS class_ids, " +
            "(SELECT COUNT(*) FROM assignment_templates t WHERE t.subject_id=s.setting_id) AS template_count, " +
            "(SELECT COUNT(*) FROM assignment_templates t WHERE t.subject_id=s.setting_id " +
            "AND UPPER(t.status)='DRAFT') AS draft_count, " +
            "(SELECT STRING_AGG(c.class_code, ', ' ORDER BY c.class_code) FROM classes c " +
            "JOIN class_subjects cs ON cs.class_id=c.class_id " +
            "WHERE cs.subject_id=s.setting_id AND c.semester_id=?) AS assigned_class_codes " +
            "FROM subject_experts se JOIN settings s ON s.setting_id=se.subject_id AND s.type='SUBJECT' " +
            "WHERE se.user_id=? " +
            "AND EXISTS (SELECT 1 FROM classes c JOIN class_subjects cs ON cs.class_id=c.class_id " +
            "WHERE cs.subject_id=s.setting_id AND c.semester_id=?) " +
            "ORDER BY s.code,s.setting_id";
        List<ExpertSubjectDTO> subjects = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, semesterId);
            statement.setInt(2, semesterId);
            statement.setInt(3, expertId);
            statement.setInt(4, semesterId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    List<Integer> classIds = new ArrayList<>();
                    Array classArray = result.getArray("class_ids");
                    try {
                        for (Object classId : (Object[]) classArray.getArray()) {
                            classIds.add(((Number) classId).intValue());
                        }
                    } finally {
                        classArray.free();
                    }
                    subjects.add(
                        new ExpertSubjectDTO(
                            result.getInt("subject_id"),
                            result.getString("subject_code"),
                            result.getString("subject_name"),
                            classIds,
                            result.getLong("template_count"),
                            result.getLong("draft_count"),
                            result.getString("assigned_class_codes")
                        )
                    );
                }
            }
        }
        return subjects;
    }

    // author: HuyLQ
    private List<ExpertTemplateDTO> loadTemplates(
        Connection connection,
        int expertId,
        int semesterId
    ) throws SQLException {
        // assignments.class_id chi ra lop dung template; assignment_scopes hien khong con class_id
        String sql =
            "SELECT t.*,s.code AS subject_code,s.name AS subject_name, " +
            "COALESCE((SELECT STRING_AGG(DISTINCT c.class_code, ', ' ORDER BY c.class_code) " +
            "FROM assignments a JOIN classes c ON c.class_id=a.class_id " +
            "JOIN class_subjects cs ON cs.class_id=c.class_id AND cs.subject_id=t.subject_id " +
            "WHERE a.template_id=t.template_id AND c.semester_id=?),'') AS class_codes " +
            "FROM assignment_templates t JOIN settings s ON s.setting_id=t.subject_id AND s.type='SUBJECT' " +
            "WHERE EXISTS (SELECT 1 FROM subject_experts se WHERE se.subject_id=t.subject_id AND se.user_id=?) " +
            "AND EXISTS (SELECT 1 FROM classes c JOIN class_subjects cs ON cs.class_id=c.class_id " +
            "WHERE cs.subject_id=t.subject_id AND c.semester_id=?) " +
            "ORDER BY t.updated_at DESC NULLS LAST,t.template_id DESC";
        List<ExpertTemplateDTO> templates = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, semesterId);
            statement.setInt(2, expertId);
            statement.setInt(3, semesterId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    templates.add(mapTemplate(result));
                }
            }
        }
        return templates;
    }

    // author: HuyLQ
    public ExpertTemplateDTO findTemplate(int expertId, int templateId) throws SQLException {
        String sql =
            "SELECT t.*,s.code AS subject_code,s.name AS subject_name,'' AS class_codes " +
            "FROM assignment_templates t JOIN settings s ON s.setting_id=t.subject_id AND s.type='SUBJECT' " +
            "WHERE t.template_id=? AND EXISTS " +
            "(SELECT 1 FROM subject_experts se WHERE se.subject_id=t.subject_id AND se.user_id=?)";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, templateId);
            statement.setInt(2, expertId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapTemplate(result);
                }
                return null;
            }
        }
    }

    // Chi cho cap nhat template thuoc mon ma Expert nay dang duoc phan cong
    // author: HuyLQ
    public boolean updateTemplate(
        int expertId,
        int templateId,
        String name,
        String description,
        String rubric,
        String status
    ) throws SQLException {
        String sql =
            "UPDATE assignment_templates t SET template_name=?,description=?,rubric=?,status=?,updated_at=clock_timestamp() " +
            "WHERE t.template_id=? AND EXISTS (SELECT 1 FROM subject_experts se " +
            "WHERE se.subject_id=t.subject_id AND se.user_id=?)";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, description);
            statement.setString(3, rubric);
            statement.setString(4, status);
            statement.setInt(5, templateId);
            statement.setInt(6, expertId);
            int updated = statement.executeUpdate();
            return updated == 1;
        }
    }

    // Tao template moi cho mon hoc thuoc quyen phu trach cua Expert
    public int createTemplate(
        int expertId,
        int subjectId,
        String name,
        String description,
        String rubric,
        String status
    ) throws SQLException {
        String sql =
            "INSERT INTO assignment_templates (subject_id, template_name, description, rubric, status) " +
            "SELECT s.setting_id, ?, ?, ?, ? " +
            "FROM settings s " +
            "JOIN subject_experts se ON se.subject_id = s.setting_id " +
            "WHERE s.setting_id = ? AND se.user_id = ? AND s.type = 'SUBJECT' " +
            "RETURNING template_id";
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, description);
            statement.setString(3, rubric);
            statement.setString(4, status);
            statement.setInt(5, subjectId);
            statement.setInt(6, expertId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0; // khong co quyen hoac subjectId khong ton tai
            }
        }
    }

    // Lay danh sach cac mon hoc ma Expert nay duoc phan cong (de hien thi dropdown lua chon khi tao template)
    public List<ExpertSubjectDTO> findAssignedSubjects(int expertId) throws SQLException {
        String sql =
            "SELECT s.setting_id AS subject_id, s.code AS subject_code, s.name AS subject_name " +
            "FROM subject_experts se " +
            "JOIN settings s ON s.setting_id = se.subject_id AND s.type = 'SUBJECT' " +
            "WHERE se.user_id = ? " +
            "ORDER BY s.code, s.name";
        List<ExpertSubjectDTO> list = new ArrayList<>();
        try (Connection connection = getDbConn(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, expertId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    list.add(
                        new ExpertSubjectDTO(
                            rs.getInt("subject_id"),
                            rs.getString("subject_code"),
                            rs.getString("subject_name"),
                            List.of(),
                            0L,
                            0L,
                            ""
                        )
                    );
                }
            }
        }
        return list;
    }

    // author: HuyLQ
    private ExpertTemplateDTO mapTemplate(ResultSet result) throws SQLException {
        Timestamp updated = result.getTimestamp("updated_at");
        java.time.LocalDateTime updatedAt = null;
        if (updated != null) {
            updatedAt = updated.toLocalDateTime();
        }
        return new ExpertTemplateDTO(
            result.getInt("template_id"),
            result.getInt("subject_id"),
            result.getString("subject_code"),
            result.getString("subject_name"),
            result.getString("template_name"),
            result.getString("description"),
            result.getString("rubric"),
            result.getString("status"),
            result.getString("class_codes"),
            updatedAt
        );
    }
}
