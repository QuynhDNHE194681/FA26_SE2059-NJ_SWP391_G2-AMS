package com.example.ams.dao;

import static org.junit.Assert.*;

import com.example.ams.dto.*;
import com.example.ams.service.ExpertDashboardService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import org.junit.*;

// Chỉ chạy trên PostgreSQL kiểm thử riêng; không dùng application.properties của nhóm.
public class ExpertDashboardDAOIntegrationTest {

    private String url;
    private String schema;

    @Before
    public void setUp() throws Exception {
        url = System.getProperty("expert.test.db.url");
        Assume.assumeTrue(url != null);
        assertTrue(
            url.equals("jdbc:postgresql://127.0.0.1:55439/postgres") ||
                url.equals("jdbc:postgresql://127.0.0.1:55441/postgres")
        );
        schema = "expert_dashboard_test_" + System.nanoTime();
        try (
            Connection connection = DriverManager.getConnection(url, "postgres", "");
            Statement statement = connection.createStatement()
        ) {
            statement.execute("CREATE SCHEMA " + schema);
            statement.execute("SET search_path TO " + schema);
            statement.execute(Files.readString(Path.of("src/main/database/schema.sql")));
            statement.execute(
                "INSERT INTO settings(setting_id,type,code,name,status) VALUES " +
                    "(1,'ROLE','EXPERT','Expert','ACTIVE'),(2,'ROLE','TEACHER','Teacher','ACTIVE')," +
                    "(100,'SUBJECT','SWP391','Software Project','ACTIVE')," +
                    "(200,'SUBJECT','PRJ301','Java Web','ACTIVE')," +
                    "(400,'SUBJECT','OTHER','Other subject','ACTIVE')," +
                    "(500,'SUBJECT','NOCLASS','Subject without classes','ACTIVE')"
            );
            statement.execute(
                "INSERT INTO settings(setting_id,type,code,name,start_date,end_date,status) VALUES " +
                    "(10,'SEMESTER','FALL2026','Fall 2026','2026-09-01','2026-12-31','ACTIVE')," +
                    "(20,'SEMESTER','SPRING2027','Spring 2027','2027-01-01','2027-04-30','ACTIVE')"
            );
            statement.execute(
                "INSERT INTO users(user_id,username,email,password,full_name,role_id,status) VALUES " +
                    "(1,'expert-a','a@example.com','test','Expert A',1,'ACTIVE')," +
                    "(2,'expert-b','b@example.com','test','Expert B',1,'ACTIVE')," +
                    "(3,'teacher','t@example.com','test','Teacher',2,'ACTIVE')," +
                    "(4,'expert-shared','shared@example.com','test','Shared Expert',1,'ACTIVE')"
            );
            statement.execute(
                "INSERT INTO subject_experts(subject_id,user_id) VALUES " + "(100,1),(200,1),(400,2),(100,4),(500,1)"
            );
            statement.execute(
                "INSERT INTO classes(class_id,semester_id,class_code,class_name,status) VALUES " +
                    "(1,10,'SE01','Class 1','ACTIVE'),(2,10,'SE02','Class 2','ACTIVE')," +
                    "(3,20,'SE03','Class 3','ACTIVE'),(4,10,'SE04','Class 4','ACTIVE')," +
                    "(5,10,'SE05','Other subject class','ACTIVE')"
            );
            statement.execute(
                "INSERT INTO class_subjects(class_id,subject_id,teacher_id) VALUES " +
                    "(1,100,3),(2,100,3),(3,100,3),(4,200,3),(5,400,3)"
            );
            statement.execute(
                "INSERT INTO assignment_templates(template_id,subject_id,template_name,status,updated_at) VALUES " +
                    "(1,100,'Draft project','DRAFT','2026-10-18 12:00'),(2,100,'Active project','ACTIVE','2026-10-18 11:00')," +
                    "(3,400,'Other expert template','ACTIVE','2026-10-18 13:00'),(4,200,'Java template','ACTIVE','2026-10-18 10:00')," +
                    "(5,500,'Template without classes','DRAFT','2026-10-18 09:00')"
            );
            statement.execute(
                "INSERT INTO assignments(class_id,template_id,teacher_id,title,start_date,due_date,status) VALUES " +
                    "(1,1,3,'Project','2026-10-01','2026-11-01','PUBLISHED')," +
                    "(2,1,3,'Second class','2026-10-01','2026-11-01','PUBLISHED')," +
                    "(1,1,3,'Same class again','2026-10-01','2026-11-01','PUBLISHED')," +
                    "(3,1,3,'Next term','2027-01-01','2027-03-01','PUBLISHED')"
            );
        }
    }

    @After
    public void tearDown() throws Exception {
        if (schema != null && schema.matches("expert_dashboard_test_[0-9]+")) {
            try (
                Connection connection = DriverManager.getConnection(url, "postgres", "");
                Statement statement = connection.createStatement()
            ) {
                statement.execute("DROP SCHEMA " + schema + " CASCADE");
            }
        }
    }

    @Test
    public void filtersCountsAndWritesAreScopedToExpertAndSemester() throws Exception {
        ExpertDashboardDAO dao = new ExpertDashboardDAO() {
            @Override
            protected Connection getDbConn() throws SQLException {
                return DriverManager.getConnection(url + "?currentSchema=" + schema, "postgres", "");
            }
        };
        assertEquals(2, dao.findSemesters().size());
        ExpertDashboardSnapshot snapshot = dao.loadSnapshot(1, 10);
        assertEquals(2, snapshot.getSubjects().size());
        assertEquals(3, snapshot.getTemplates().size());
        assertEquals(1, snapshot.getTemplates().get(0).getId());
        assertEquals("SE01, SE02", snapshot.getTemplates().get(0).getClassCodes());
        long classes = 0;
        long drafts = 0;
        for (ExpertSubjectDTO subject : snapshot.getSubjects()) {
            classes += subject.getClassCount();
            drafts += subject.getDraftCount();
        }
        assertEquals(3, classes);
        assertEquals(1, drafts);
        assertEquals(1, dao.loadSnapshot(2, 10).getTemplates().size());
        assertEquals(2, dao.loadSnapshot(4, 10).getTemplates().size());
        ExpertDashboardSnapshot nextTerm = dao.loadSnapshot(1, 20);
        assertEquals(1, nextTerm.getSubjects().size());
        assertEquals(2, nextTerm.getTemplates().size());
        assertEquals("SE03", nextTerm.getTemplates().get(0).getClassCodes());
        assertTrue(dao.loadSnapshot(1, 999).getSubjects().isEmpty());
        assertTrue(dao.loadSnapshot(999, 10).getTemplates().isEmpty());
        assertNull(dao.findTemplate(2, 1));
        assertFalse(dao.updateTemplate(2, 1, "Forbidden change", "", "", "ACTIVE"));
        assertEquals("Draft project", dao.findTemplate(1, 1).getName());
        assertTrue(dao.updateTemplate(1, 1, "Updated project", "Description", "Rubric", "ACTIVE"));
        assertEquals("Updated project", dao.findTemplate(1, 1).getName());
        // Expert cùng được phân công môn 100 nhìn thấy cùng template sau khi cập nhật.
        assertEquals("Updated project", dao.findTemplate(4, 1).getName());
        for (ExpertSubjectDTO subject : dao.loadSnapshot(1, 10).getSubjects()) {
            assertEquals(0, subject.getDraftCount());
        }
    }

    @Test
    public void multiSubjectClassesAreCountedOnceAndSubjectFiltersStillWork() throws Exception {
        try (
            Connection connection = DriverManager.getConnection(url + "?currentSchema=" + schema, "postgres", "");
            Statement statement = connection.createStatement()
        ) {
            statement.execute("INSERT INTO class_subjects(class_id,subject_id,teacher_id) VALUES (1,200,3)");
        }
        ExpertDashboardDAO dao = new ExpertDashboardDAO() {
            @Override
            protected Connection getDbConn() throws SQLException {
                return DriverManager.getConnection(url + "?currentSchema=" + schema, "postgres", "");
            }
        };
        ExpertDashboardService service = new ExpertDashboardService(dao);
        ExpertDashboardDTO all = service.loadDashboard(1, "10", null);
        assertEquals(2, all.getSubjectCount());
        assertEquals(3, all.getClassCount());
        assertEquals(3, all.getTemplateCount());
        ExpertDashboardDTO java = service.loadDashboard(1, "10", "200");
        assertEquals(1, java.getSubjectCount());
        assertEquals(2, java.getClassCount());
        assertEquals(1, java.getTemplateCount());
        assertEquals("Java template", java.getTemplates().get(0).getName());
    }
}
