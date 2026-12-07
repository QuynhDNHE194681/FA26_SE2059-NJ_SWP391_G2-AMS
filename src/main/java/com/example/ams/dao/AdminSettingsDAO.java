package com.example.ams.dao;

import com.example.ams.dto.AdminSemesterDTO;
import com.example.ams.entity.Subject;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý danh mục học kỳ và môn học trong bảng đa hình settings:
 * type = 'SEMESTER' hoặc type = 'SUBJECT'
 */
public class AdminSettingsDAO extends BaseDAO {

    public List<Subject> findSubjects() throws SQLException {
        return findSubjects(null, null);
    }

    public List<Subject> findSubjects(String search, String category) throws SQLException {
        String sql = "SELECT setting_id AS subject_id, code AS subject_code, name AS subject_name, "
                + "category, level, credit, status "
                + "FROM settings WHERE type = 'SUBJECT' "
                + "AND (? = '' OR code ILIKE ? OR name ILIKE ? OR COALESCE(category, '') ILIKE ? OR COALESCE(level, '') ILIKE ?) "
                + "AND (? = '' OR category = ?) ORDER BY code";
        try (Connection connection = getDbConn();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String query = search == null ? "" : search.strip();
            String pattern = "%" + query + "%";
            statement.setString(1, query);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            statement.setString(4, pattern);
            statement.setString(5, pattern);
            statement.setString(6, category == null ? "" : category.strip());
            statement.setString(7, category == null ? "" : category.strip());
            try (ResultSet result = statement.executeQuery()) {
            List<Subject> subjects = new ArrayList<>();
            while (result.next()) {
                Subject subject = new Subject();
                subject.setId(result.getInt("subject_id"));
                subject.setSubjectCode(result.getString("subject_code"));
                subject.setSubjectName(result.getString("subject_name"));
                subject.setCategory(result.getString("category"));
                subject.setLevel(result.getString("level"));
                int credit = result.getInt("credit");
                subject.setCredit(result.wasNull() ? null : credit);
                subjects.add(subject);
            }
                return subjects;
            }
        }
    }

    public Subject findSubjectById(int subjectId) throws SQLException {
        String sql = "SELECT setting_id AS subject_id, code AS subject_code, name AS subject_name, description, "
                + "category, level, credit, status, created_at, updated_at "
                + "FROM settings WHERE setting_id = ? AND type = 'SUBJECT'";
        try (Connection connection = getDbConn();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, subjectId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                Subject subject = new Subject();
                subject.setId(result.getInt("subject_id"));
                subject.setSubjectCode(result.getString("subject_code"));
                subject.setSubjectName(result.getString("subject_name"));
                subject.setDescription(result.getString("description"));
                subject.setCategory(result.getString("category"));
                subject.setLevel(result.getString("level"));
                int credit = result.getInt("credit");
                subject.setCredit(result.wasNull() ? null : credit);
                subject.setCreatedAt(result.getTimestamp("created_at"));
                subject.setUpdatedAt(result.getTimestamp("updated_at"));
                return subject;
            }
        }
    }

    public int createSubject(Subject subject) throws SQLException {
        String sql = "INSERT INTO settings (type, code, name, category, level, credit, description, status, created_at, updated_at) "
                + "VALUES ('SUBJECT', ?, ?, ?, ?, ?, ?, 'ACTIVE', NOW(), NOW())";
        try (Connection connection = getDbConn();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, subject.getSubjectCode());
            statement.setString(2, subject.getSubjectName());
            statement.setString(3, subject.getCategory());
            statement.setString(4, subject.getLevel());
            if (subject.getCredit() == null) statement.setNull(5, java.sql.Types.INTEGER);
            else statement.setInt(5, subject.getCredit());
            statement.setString(6, subject.getDescription());
            return insertData(statement);
        }
    }

    public List<AdminSemesterDTO> findSemesters() throws SQLException {
        return findSemesters(null);
    }

    public List<AdminSemesterDTO> findSemesters(String search) throws SQLException {
        String sql = "SELECT setting_id AS semester_id, name, start_date, end_date, status "
                + "FROM settings WHERE type = 'SEMESTER' AND (? = '' OR name ILIKE ? OR status ILIKE ?) "
                + "ORDER BY start_date DESC NULLS LAST, setting_id DESC";
        try (Connection connection = getDbConn();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String query = search == null ? "" : search.strip();
            statement.setString(1, query);
            statement.setString(2, "%" + query + "%");
            statement.setString(3, "%" + query + "%");
            try (ResultSet result = statement.executeQuery()) {
            List<AdminSemesterDTO> semesters = new ArrayList<>();
            while (result.next()) {
                Date start = result.getDate("start_date");
                Date end = result.getDate("end_date");
                semesters.add(new AdminSemesterDTO(
                        result.getInt("semester_id"), result.getString("name"),
                        start == null ? null : start.toLocalDate(),
                        end == null ? null : end.toLocalDate(), result.getString("status")));
            }
                return semesters;
            }
        }
    }

    public int createSemester(String name, LocalDate startDate, LocalDate endDate, boolean active)
            throws SQLException {
        String sql = "INSERT INTO settings (type, code, name, start_date, end_date, status, created_at, updated_at) "
                + "VALUES ('SEMESTER', ?, ?, ?, ?, ?, NOW(), NOW())";
        try (Connection connection = getDbConn()) {
            connection.setAutoCommit(false);
            try {
                if (active) {
                    try (PreparedStatement deactivate = connection.prepareStatement(
                            "UPDATE settings SET status='INACTIVE' WHERE type='SEMESTER' AND status='ACTIVE'")) {
                        deactivate.executeUpdate();
                    }
                }
                int id;
                try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setString(1, name); // code = name
                    statement.setString(2, name);
                    statement.setDate(3, Date.valueOf(startDate));
                    statement.setDate(4, Date.valueOf(endDate));
                    statement.setString(5, active ? "ACTIVE" : "INACTIVE");
                    id = insertData(statement);
                }
                connection.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public boolean activateSemester(int semesterId) throws SQLException {
        try (Connection connection = getDbConn()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement deactivate = connection.prepareStatement(
                        "UPDATE settings SET status='INACTIVE' WHERE type='SEMESTER' AND status='ACTIVE'")) {
                    deactivate.executeUpdate();
                }
                int updated;
                try (PreparedStatement activate = connection.prepareStatement(
                        "UPDATE settings SET status='ACTIVE' WHERE setting_id=? AND type='SEMESTER'")) {
                    activate.setInt(1, semesterId);
                    updated = activate.executeUpdate();
                }
                if (updated == 1) connection.commit();
                else connection.rollback();
                return updated == 1;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
