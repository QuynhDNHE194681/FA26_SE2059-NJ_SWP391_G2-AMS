package com.example.ams.dao;

import com.example.ams.dto.TeacherScopeForm;
import java.sql.*;
import java.util.*;

/** HuyLQ update: Luu scope va giao task trong assignment do Teacher phu trach */
public class TeacherScopeDAO extends BaseDAO {

    /** HuyLQ update: Mo connection de service quan ly transaction */
    public Connection openConnection() throws SQLException {
        return getDbConn();
    }

    /** HuyLQ update: Kiem tra assignment thuoc Teacher va lay de bai rubric */
    public Map<String, Object> assignment(
        Connection connection,
        int assignmentId,
        int teacherId,
        boolean lock
    ) throws SQLException {
        return first(
            query(
                connection,
                """
                SELECT a.*, c.class_code, c.class_name, c.status AS class_status,
                       sem.status AS semester_status, sub.code AS subject_code, sub.name AS subject_name,
                       at.rubric, EXISTS (SELECT 1 FROM class_subjects cs
                         WHERE cs.class_id=a.class_id AND cs.subject_id=at.subject_id
                           AND cs.teacher_id=a.teacher_id AND UPPER(cs.status)='ACTIVE') AS teacher_assigned
                FROM assignments a JOIN classes c ON c.class_id=a.class_id
                JOIN settings sem ON sem.setting_id=c.semester_id
                JOIN assignment_templates at ON at.template_id=a.template_id
                JOIN settings sub ON sub.setting_id=at.subject_id
                WHERE a.assignment_id=? AND a.teacher_id=?
                """ + (lock ? " FOR UPDATE OF a" : ""),
                assignmentId,
                teacherId
            )
        );
    }

    /** HuyLQ update: Danh sach scope chi cua assignment da chon */
    public List<Map<String, Object>> scopes(Connection connection, int assignmentId) throws SQLException {
        return query(
            connection,
            """
            SELECT s.*, COALESCE(s.scope_title,a.title) AS title,
                   COALESCE(g.group_name,u.full_name) AS target_name
            FROM assignment_scopes s JOIN assignments a ON a.assignment_id=s.assignment_id
            LEFT JOIN groups g ON g.group_id=s.group_id LEFT JOIN users u ON u.user_id=s.student_id
            WHERE s.assignment_id=? AND s.scope_type='CLASS' ORDER BY s.scope_id
            """,
            assignmentId
        );
    }

    /** HuyLQ update: Doc scope voi ID assignment va khoa khi cap nhat */
    public Map<String, Object> scope(
        Connection connection,
        int assignmentId,
        int scopeId,
        boolean lock
    ) throws SQLException {
        return first(
            query(
                connection,
                """
                SELECT s.*, COALESCE(s.scope_title,a.title) AS title,
                       CASE WHEN s.scope_title IS NULL THEN COALESCE(s.learning_objectives,a.description)
                            ELSE s.learning_objectives END AS objectives,
                       CASE WHEN s.scope_title IS NULL THEN COALESCE(s.assessment_criteria,at.rubric)
                            ELSE s.assessment_criteria END AS criteria,
                       COALESCE(g.group_name,u.full_name) AS target_name
                FROM assignment_scopes s JOIN assignments a ON a.assignment_id=s.assignment_id
                JOIN assignment_templates at ON at.template_id=a.template_id
                LEFT JOIN groups g ON g.group_id=s.group_id LEFT JOIN users u ON u.user_id=s.student_id
                WHERE s.assignment_id=? AND s.scope_id=? AND s.scope_type='CLASS'
                """ + (lock ? " FOR UPDATE OF s" : ""),
                assignmentId,
                scopeId
            )
        );
    }

    /** HuyLQ update: Lay sinh vien dang hoc trong lop cua assignment */
    public List<Map<String, Object>> assignees(Connection connection, int assignmentId) throws SQLException {
        return query(
            connection,
            """
            SELECT u.user_id AS id, u.full_name || ' (' || u.username || ')' AS name
            FROM assignments a JOIN class_students cs ON cs.class_id=a.class_id
            JOIN users u ON u.user_id=cs.user_id JOIN settings role ON role.setting_id=u.role_id
            WHERE a.assignment_id=? AND UPPER(cs.status) IN ('ACTIVE','ENROLLED')
              AND UPPER(u.status)='ACTIVE' AND role.code='STUDENT'
            ORDER BY u.full_name, u.user_id
            """,
            assignmentId
        );
    }

    /** HuyLQ update: Lay task truc tiep theo assignment khong phu thuoc scope */
    public List<Map<String, Object>> tasks(Connection connection, int assignmentId) throws SQLException {
        return query(
            connection,
            """
            SELECT t.* FROM tasks t
            WHERE t.assignment_id=? ORDER BY t.display_order NULLS LAST, t.task_id
            """,
            assignmentId
        );
    }

    /** HuyLQ update: Tao scope voi noi dung va doi tuong trong assignment */
    public void createScope(Connection connection, int assignmentId, TeacherScopeForm form) throws SQLException {
        update(
            connection,
            """
            INSERT INTO assignment_scopes (assignment_id, scope_title, learning_objectives,
                reference_materials, assessment_criteria, scope_type, group_id, student_id, status, closed_at)
            VALUES (?,?,?,?,?,?,?,?,?,CASE WHEN ?='CLOSED' THEN CURRENT_TIMESTAMP END)
            """,
            assignmentId,
            form.title(),
            form.objectives(),
            form.references(),
            form.criteria(),
            "CLASS",
            null,
            null,
            form.status(),
            form.status()
        );
    }

    /** HuyLQ update: Sua noi dung scope giu tieu chi cu va ghi closed_at khi Teacher dong scope */
    public void updateScope(Connection connection, int assignmentId, TeacherScopeForm form) throws SQLException {
        update(
            connection,
            """
            UPDATE assignment_scopes SET scope_title=?, learning_objectives=?, reference_materials=?,
                scope_type=?, group_id=?, student_id=?, status=?,
                closed_at=CASE WHEN ?='CLOSED' THEN COALESCE(closed_at,CURRENT_TIMESTAMP) ELSE closed_at END,
                updated_at=CURRENT_TIMESTAMP WHERE scope_id=? AND assignment_id=?
            """,
            form.title(),
            form.objectives(),
            form.references(),
            "CLASS",
            null,
            null,
            form.status(),
            form.status(),
            form.scopeId(),
            assignmentId
        );
    }

    /** HuyLQ update: Xoa scope sau khi service da kiem tra cac rang buoc */
    public void deleteScope(Connection connection, int assignmentId, int scopeId) throws SQLException {
        update(connection, "DELETE FROM assignment_scopes WHERE assignment_id=? AND scope_id=?", assignmentId, scopeId);
    }

    /** HuyLQ update: Khoa task trong dung assignment truoc khi sua hoac xoa */
    public Map<String, Object> task(Connection connection, int assignmentId, int taskId) throws SQLException {
        return first(
            query(
                connection,
                "SELECT * FROM tasks WHERE assignment_id=? AND task_id=? FOR UPDATE",
                assignmentId,
                taskId
            )
        );
    }

    /** HuyLQ update: Chan sua task da bat dau hoac da co lich su */
    public boolean hasTaskHistory(Connection connection, int taskId) throws SQLException {
        return exists(
            connection,
            """
            SELECT EXISTS (SELECT 1 FROM time_logs WHERE task_id=?) OR EXISTS
              (SELECT 1 FROM audit_logs WHERE target_entity='TASK' AND target_id=?
               AND action IN ('TASK_STARTED','TASK_COMPLETED'))
            """,
            taskId,
            taskId
        );
    }

    /** HuyLQ update: Them task chung ca lop voi assignee_id null va ghi Teacher la nguoi tao */
    public void createTask(
        Connection connection,
        int assignmentId,
        int teacherId,
        String name,
        String description
    ) throws SQLException {
        update(
            connection,
            """
            INSERT INTO tasks (assignment_id,assigner_id,assignee_id,task_name,description,status,display_order)
            SELECT ?,?,NULL,?,?,'PENDING',COALESCE(MAX(display_order),0)+1 FROM tasks WHERE assignment_id=?
            """,
            assignmentId,
            teacherId,
            name,
            description,
            assignmentId
        );
    }

    /** HuyLQ update: Sua noi dung task chung cho ca lop khi task con duoc phep sua */
    public void updateTask(
        Connection connection,
        int assignmentId,
        int taskId,
        String name,
        String description
    ) throws SQLException {
        update(
            connection,
            """
            UPDATE tasks SET assignee_id=NULL,task_name=?,description=?,updated_at=CURRENT_TIMESTAMP
            WHERE assignment_id=? AND task_id=? AND status='PENDING'
            """,
            name,
            description,
            assignmentId,
            taskId
        );
    }

    /** HuyLQ update: Xoa task PENDING chua co du lieu thuc hien */
    public void deleteTask(Connection connection, int assignmentId, int taskId) throws SQLException {
        update(
            connection,
            "DELETE FROM tasks WHERE assignment_id=? AND task_id=? AND status='PENDING'",
            assignmentId,
            taskId
        );
    }

    /** HuyLQ update: Doc ket qua SQL theo ten cot de JSP su dung */
    private List<Map<String, Object>> query(Connection connection, String sql, Object... args) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, args);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= result.getMetaData().getColumnCount(); i++) {
                        row.put(result.getMetaData().getColumnLabel(i), result.getObject(i));
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    /** HuyLQ update: Tra dong dau tien hoac null khi khong tim thay */
    private Map<String, Object> first(List<Map<String, Object>> rows) {
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** HuyLQ update: Doc ket qua kiem tra ton tai bang SQL co tham so */
    private boolean exists(Connection connection, String sql, Object... args) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, args);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getBoolean(1);
            }
        }
    }

    /** HuyLQ update: Thuc hien thay doi va kiem tra dung mot ban ghi */
    private void update(Connection connection, String sql, Object... args) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, args);
            if (statement.executeUpdate() != 1) throw new SQLException("The requested record could not be saved.");
        }
    }

    /** HuyLQ update: Gan gia tri vao PreparedStatement de tranh ghep chuoi SQL */
    private void bind(PreparedStatement statement, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) statement.setObject(i + 1, args[i]);
    }
}
