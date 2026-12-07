package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dto.TeacherScopeForm;
import com.example.ams.util.AppConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import org.junit.*;

/** HuyLQ update: Kiem tra CRUD scope va giao task tren PostgreSQL kiem thu rieng */
public class TeacherScopeServiceIntegrationTest {

    private String url;
    private String schema;
    private TeacherScopeService service;

    @Before
    public void setUp() throws Exception {
        url = System.getProperty("teacher.scope.test.db.url");
        Assume.assumeTrue(url != null);
        assertEquals("jdbc:postgresql://127.0.0.1:55471/teacher_scope_check", url);
        schema = "teacher_scope_test_" + System.nanoTime();
        try (Connection c = DriverManager.getConnection(url, "postgres", ""); Statement s = c.createStatement()) {
            s.execute("CREATE SCHEMA " + schema);
            s.execute("SET search_path TO " + schema + ",public");
            s.execute(Files.readString(Path.of("src/main/database/schemaf.sql")));
            s.execute(
                """
                INSERT INTO settings(setting_id,type,code,name,status) VALUES
                (1,'ROLE','TEACHER','Teacher','ACTIVE'),(2,'ROLE','STUDENT','Student','ACTIVE'),
                (5,'SUBJECT','TEST','Test Subject','ACTIVE');
                INSERT INTO settings(setting_id,type,code,name,start_date,end_date,status) VALUES
                (4,'SEMESTER','TEST','Test Semester',CURRENT_DATE-30,CURRENT_DATE+30,'ACTIVE');
                INSERT INTO users(user_id,role_id,username,email,full_name,status) VALUES
                (1,1,'teacher','teacher@test.com','Teacher One','ACTIVE'),
                (2,1,'other','other@test.com','Teacher Two','ACTIVE'),
                (3,2,'member','member@test.com','Member One','ACTIVE'),
                (4,2,'member2','member2@test.com','Member Two','ACTIVE'),
                (5,2,'outsider','out@test.com','Outsider','ACTIVE');
                INSERT INTO classes(class_id,semester_id,class_code,class_name,status) VALUES
                (1,4,'C1','Class One','ACTIVE'),(2,4,'C2','Class Two','ACTIVE');
                INSERT INTO class_subjects(class_id,subject_id,teacher_id) VALUES(1,5,1),(2,5,2);
                INSERT INTO class_students(class_id,user_id,status) VALUES
                (1,3,'ACTIVE'),(1,4,'ACTIVE'),(2,5,'ACTIVE');
                INSERT INTO groups(group_id,class_id,group_name,status) VALUES
                (1,1,'Group One','ACTIVE'),(2,1,'Group Two','ACTIVE'),(3,2,'Other Class','ACTIVE');
                INSERT INTO group_students(group_id,user_id,status) VALUES(1,3,'ACTIVE'),(2,4,'ACTIVE'),(3,5,'ACTIVE');
                INSERT INTO assignment_templates(template_id,subject_id,template_name,rubric,status)
                VALUES(1,5,'Template','Rubric from template','ACTIVE');
                INSERT INTO assignments(assignment_id,class_id,template_id,teacher_id,title,description,start_date,due_date,status)
                VALUES(1,1,1,1,'Assignment One','Assignment description',CURRENT_TIMESTAMP-INTERVAL '1 day',
                CURRENT_TIMESTAMP+INTERVAL '10 days','PUBLISHED'),
                (2,2,1,2,'Other Assignment','Other',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP+INTERVAL '10 days','DRAFT');
                """
            );
        }
        AppConfig.setOverride("db.url", url + "?currentSchema=" + schema + ",public");
        AppConfig.setOverride("db.username", "postgres");
        AppConfig.setOverride("db.password", "");
        service = new TeacherScopeService();
    }

    @After
    public void tearDown() throws Exception {
        if (schema == null) return;
        AppConfig.setOverride("db.url", null);
        AppConfig.setOverride("db.username", null);
        AppConfig.setOverride("db.password", null);
        try (Connection c = DriverManager.getConnection(url, "postgres", ""); Statement s = c.createStatement()) {
            s.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }

    @Test
    public void scopeCrudStoresGuidanceAndKeepsAssignmentContext() throws Exception {
        Map<String, Object> initial = service.page(1, 1, null);
        assertEquals("Assignment description", row(initial.get("assignment")).get("description"));
        assertEquals(Boolean.FALSE, initial.get("readOnly"));
        service.saveScope(1, 1, form(null, "ACTIVE"));
        int scopeId = scopeId();
        Map<String, Object> scope = row(service.page(1, 1, scopeId).get("scope"));
        assertEquals("Guide", scope.get("title"));
        assertEquals("Knowledge", scope.get("objectives"));
        assertEquals("https://example.com/reference", scope.get("reference_materials"));
        assertNull(scope.get("criteria"));
        service.saveScope(
            1,
            1,
            new TeacherScopeForm(scopeId, "Updated", "New knowledge", null, "New criteria", "ACTIVE")
        );
        assertEquals("Updated", row(service.page(1, 1, scopeId).get("scope")).get("title"));
        service.saveScope(1, 1, new TeacherScopeForm(scopeId, "Updated", null, null, null, "ACTIVE"));
        assertNull(row(service.page(1, 1, scopeId).get("scope")).get("objectives"));
        assertNull(row(service.page(1, 1, scopeId).get("scope")).get("criteria"));
        service.deleteScope(1, 1, scopeId);
        assertEquals(0, list(service.page(1, 1, null).get("scopes")).size());
    }

    @Test
    public void sharedScopesAllowMultipleGuidesAndRejectOtherTeachers() throws Exception {
        assertThrows(NoSuchElementException.class, () -> service.page(1, 2, null));
        assertThrows(NoSuchElementException.class, () -> service.saveScope(1, 2, form(null, "ACTIVE")));
        service.saveScope(1, 1, form(null, "ACTIVE"));
        int id = scopeId();
        assertThrows(NoSuchElementException.class, () -> service.page(2, 2, id));
        service.saveScope(1, 1, new TeacherScopeForm(null, "Database design", "Design", null, null, "ACTIVE"));
        assertEquals(2, list(service.page(1, 1, null).get("scopes")).size());
        var students = new com.example.ams.dao.StudentScopeDAO();
        assertNotNull(students.findVisibleById(3, id));
        assertNotNull(students.findVisibleById(4, id));
        assertNull(students.findVisibleById(5, id));
    }

    @Test
    public void sharedTaskCrudPreservesStartedWork() throws Exception {
        service.saveScope(1, 1, form(null, "ACTIVE"));
        int scopeId = scopeId();
        service.saveTask(1, 1, null, "Analyze", "Read the guide");
        Map<String, Object> task = list(service.page(1, 1, null).get("tasks")).get(0);
        int taskId = ((Number) task.get("task_id")).intValue();
        assertEquals(1, ((Number) task.get("assigner_id")).intValue());
        assertEquals("PENDING", task.get("status"));
        service.saveTask(1, 1, taskId, "Analyze updated", "Read references");
        assertEquals(
            "Analyze updated",
            list(service.page(1, 1, null).get("tasks"))
                .get(0)
                .get("task_name")
        );
        service.deleteScope(1, 1, scopeId);
        assertEquals(1, list(service.page(1, 1, null).get("tasks")).size());
        execute("UPDATE tasks SET status='IN_PROGRESS' WHERE task_id=" + taskId);
        assertThrows(IllegalArgumentException.class, () -> service.saveTask(1, 1, taskId, "Overwrite", null));
        assertThrows(IllegalArgumentException.class, () -> service.deleteTask(1, 1, taskId));
        assertEquals(
            Boolean.FALSE,
            list(service.page(1, 1, null).get("tasks"))
                .get(0)
                .get("editable")
        );
        service.saveTask(1, 1, null, "Removable", null);
        int removable = (
            (Number) list(service.page(1, 1, null).get("tasks"))
                .get(1)
                .get("task_id")
        ).intValue();
        service.deleteTask(1, 1, removable);
        assertEquals(1, list(service.page(1, 1, null).get("tasks")).size());
    }

    @Test
    public void individualScopeAndClosedAssignmentApplySameGuards() throws Exception {
        service.saveScope(1, 1, form(null, "ACTIVE"));
        int scopeId = scopeId();
        service.saveTask(1, 1, null, "Class task", null);
        execute("UPDATE assignments SET status='CLOSED' WHERE assignment_id=1");
        assertEquals(Boolean.TRUE, service.page(1, 1, scopeId).get("readOnly"));
        assertThrows(IllegalArgumentException.class, () -> service.saveTask(1, 1, null, "Late task", null));
        execute(
            "UPDATE assignments SET status='PUBLISHED',due_date=CURRENT_TIMESTAMP-INTERVAL '1 hour' WHERE assignment_id=1"
        );
        assertEquals(Boolean.TRUE, service.page(1, 1, null).get("readOnly"));
    }

    @Test
    public void closedScopeRecordsTimestampAndIsReadOnly() throws Exception {
        service.saveScope(1, 1, form(null, "ACTIVE"));
        int scopeId = scopeId();
        service.saveScope(1, 1, form(scopeId, "CLOSED"));
        Map<String, Object> page = service.page(1, 1, scopeId);
        assertNotNull(row(page.get("scope")).get("closed_at"));
        assertEquals(Boolean.TRUE, page.get("scopeReadOnly"));
        assertThrows(IllegalArgumentException.class, () -> service.saveScope(1, 1, form(scopeId, "ACTIVE")));
        service.saveTask(1, 1, null, "Task independent of closed scope", null);
        assertThrows(IllegalArgumentException.class, () -> service.deleteScope(1, 1, scopeId));
    }

    @Test
    public void serverValidatesMissingAndOversizedValues() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> service.saveScope(1, 1, form(null, null)));
        assertThrows(IllegalArgumentException.class, () ->
            service.saveScope(1, 1, new TeacherScopeForm(null, " ", null, null, null, "ACTIVE"))
        );
        assertThrows(IllegalArgumentException.class, () ->
            service.saveScope(1, 1, new TeacherScopeForm(null, "x".repeat(201), null, null, null, "ACTIVE"))
        );
        assertThrows(IllegalArgumentException.class, () ->
            service.saveScope(1, 1, new TeacherScopeForm(null, "Guide", "x".repeat(2001), null, null, "ACTIVE"))
        );
        assertThrows(IllegalArgumentException.class, () -> service.saveTask(1, 1, null, " ", null));
        assertEquals(0, list(service.page(1, 1, null).get("scopes")).size());
    }

    @Test
    public void sharedTaskIsOneRowVisibleToWholeClassAndFutureMembers() throws Exception {
        service.saveTask(1, 1, null, "Class task", "Shared instructions");
        var rows = list(service.page(1, 1, null).get("tasks"));
        assertEquals(1, rows.size());
        assertNull(rows.get(0).get("assignee_id"));
        var tasks = new TaskService(new com.example.ams.dao.TaskDAO());
        assertEquals(1, tasks.getTasksByStudent(3, 1, "ALL", null).size());
        assertEquals(1, tasks.getTasksByStudent(4, 1, "ALL", null).size());
        assertEquals(0, tasks.getTasksByStudent(5, 1, "ALL", null).size());
        execute("INSERT INTO class_students(class_id,user_id,status) VALUES (1,5,'ACTIVE')");
        assertEquals(1, tasks.getTasksByStudent(5, 1, "ALL", null).size());
        int id = ((Number) rows.get(0).get("task_id")).intValue();
        service.saveTask(1, 1, id, "Updated class task", "Updated instructions");
        assertEquals("Updated class task", tasks.getTasksByStudent(4, 1, "ALL", null).get(0).getTaskName());
        assertNotNull(tasks.advanceTaskStatus(id, 3));
        service.deleteTask(1, 1, id);
        assertEquals(0, tasks.getTasksByStudent(3, 1, "ALL", null).size());
    }

    @Test
    public void migrationAllowsSharedTasksOnOldDatabaseAndIsRepeatable() throws Exception {
        execute("ALTER TABLE tasks ALTER COLUMN assignee_id SET NOT NULL");
        String migration = Files.readString(Path.of("src/main/database/migrations/20261124_classwide_tasks.sql"));
        execute(migration);
        execute(migration);
        service.saveTask(1, 1, null, "Shared after migration", null);
        assertNull(
            list(service.page(1, 1, null).get("tasks"))
                .get(0)
                .get("assignee_id")
        );
    }

    private TeacherScopeForm form(Integer id, String status) {
        return new TeacherScopeForm(id, "Guide", "Knowledge", "https://example.com/reference", "Criteria", status);
    }

    private int scopeId() throws SQLException {
        return (
            (Number) list(service.page(1, 1, null).get("scopes"))
                .get(0)
                .get("scope_id")
        ).intValue();
    }

    private void execute(String sql) throws SQLException {
        try (
            Connection c = DriverManager.getConnection(url + "?currentSchema=" + schema + ",public", "postgres", "");
            Statement s = c.createStatement()
        ) {
            s.execute(sql);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> row(Object value) {
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> list(Object value) {
        return (List<Map<String, Object>>) value;
    }
}
