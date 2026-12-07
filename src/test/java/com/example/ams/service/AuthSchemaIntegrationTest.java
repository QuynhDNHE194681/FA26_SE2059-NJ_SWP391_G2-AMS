package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.AdminDashboardDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.dao.VerificationCodeDAO;
import com.example.ams.dto.AdminDashboardDTO;
import com.example.ams.dto.AdminUserDTO;
import com.example.ams.dto.GoogleAccountDTO;
import com.example.ams.dto.LoginRequestDTO;
import com.example.ams.entity.User;
import com.example.ams.util.PasswordUtil;
import com.example.ams.util.SessionUtil;
import com.example.ams.util.VerificationTokenUtil;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

/** Kiểm tra DAO thật với schema role_id; chỉ chạy trên PostgreSQL kiểm thử riêng. */
public class AuthSchemaIntegrationTest {

    private String url;
    private String schema;
    private String passwordHash;
    private UserDAO users;

    @Before
    public void setUp() throws Exception {
        url = System.getProperty("auth.schema.test.db.url");
        Assume.assumeTrue(url != null);
        // Không lấy thông tin từ application.properties hoặc truy cập database của nhóm.
        assertEquals("jdbc:postgresql://127.0.0.1:55441/postgres", url);
        schema = "auth_role_test_" + System.nanoTime();
        passwordHash = PasswordUtil.hash("Password1");
        try (
            Connection connection = DriverManager.getConnection(url, "postgres", "");
            Statement statement = connection.createStatement()
        ) {
            statement.execute("CREATE SCHEMA " + schema);
            statement.execute("SET search_path TO " + schema);
            statement.execute(Files.readString(Path.of("src/main/database/schema.sql")));
            statement.execute(
                "INSERT INTO settings(setting_id,type,code,name,status) VALUES " +
                    "(1,'ROLE','ADMIN','Admin','ACTIVE')," +
                    "(2,'ROLE','STUDENT','Student','ACTIVE')," +
                    "(3,'ROLE','TEACHER','Teacher','ACTIVE')," +
                    "(4,'ROLE','EXPERT','Expert','ACTIVE')"
            );
            statement.execute(
                "INSERT INTO settings(setting_id,type,code,name,status,category,level,credit) " +
                    "VALUES(5,'SUBJECT','JAVA','Java','ACTIVE','Programming','Basic',3)"
            );
            try (
                PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO users(username,email,password,full_name,role_id,status) VALUES " +
                        "('schema-admin','admin.schema@gmail.com',?,'Admin',1,'ACTIVE')," +
                        "('schema-pending','pending.schema@gmail.com',?,'Pending',2,'PENDING')"
                )
            ) {
                insert.setString(1, passwordHash);
                insert.setString(2, passwordHash);
                insert.executeUpdate();
            }
        }
        users = new UserDAO() {
            @Override
            protected Connection getDbConn() throws SQLException {
                return testConnection();
            }
        };
    }

    private Connection testConnection() throws SQLException {
        return DriverManager.getConnection(url + "?currentSchema=" + schema, "postgres", "");
    }

    @After
    public void tearDown() throws Exception {
        if (schema != null && schema.matches("auth_role_test_[0-9]+")) {
            try (
                Connection connection = DriverManager.getConnection(url, "postgres", "");
                Statement statement = connection.createStatement()
            ) {
                statement.execute("DROP SCHEMA " + schema + " CASCADE");
            }
        }
    }

    @Test
    public void logsInAndReloadsTheAccountWithoutAUsersRoleColumn() throws Exception {
        AuthService service = new AuthService(users, new SessionUtil());
        AuthService.LoginResult result = service.login(new LoginRequestDTO("schema-admin", "Password1"));
        assertEquals(AuthService.LoginStatus.ACTIVE, result.status());
        assertEquals("ADMIN", result.user().getRole());
        assertNotNull(result.session());
        // AuthenticationFilter dùng findById ở yêu cầu sau đăng nhập.
        assertEquals("ADMIN", users.findById(result.user().getId()).getRole());
        assertNull(users.findByUsername("missing-user"));
        assertNull(users.findById(-1));
    }

    @Test
    public void looksUpResetIdentifiersAndActiveRoles() throws Exception {
        assertEquals("ADMIN", users.findByUsernameOrEmail("admin.schema@gmail.com").getRole());
        assertEquals("PENDING", users.findByUsernameOrEmail("schema-pending").getStatus());
        List<User> admins = users.findActiveByRole("admin");
        assertEquals(1, admins.size());
        assertEquals("schema-admin", admins.get(0).getUsername());
    }

    @Test
    public void preservesAdminFiltersAndOptionalPasswordUpdates() throws Exception {
        User teacher = account("managed-teacher", "TEACHER");
        int id = users.createAdminUser(teacher);
        assertTrue(id > 0);
        assertEquals(1, users.countAdminUsers("managed", "TEACHER", "ACTIVE"));
        List<AdminUserDTO> found = users.findAdminUsers("managed", "TEACHER", "ACTIVE", 0, 10);
        assertEquals(1, found.size());
        assertEquals("TEACHER", found.get(0).getRole());
        assertNotNull(found.get(0).getUpdatedAt());
        assertTrue(users.updateAdminUser(id, teacher.getUsername(), teacher.getEmail(), "Updated", "EXPERT"));
        assertEquals("EXPERT", users.findAdminUserById(id).getRole());
        assertEquals(passwordHash, users.findById(id).getPassword());
        String changedHash = PasswordUtil.hash("ChangedPassword1");
        assertTrue(
            users.updateAdminUser(id, teacher.getUsername(), teacher.getEmail(), "Updated", "STUDENT", changedHash)
        );
        assertTrue(PasswordUtil.matches("ChangedPassword1", users.findById(id).getPassword()));
        assertEquals("STUDENT", users.findById(id).getRole());
    }

    @Test
    public void savesAUserThroughTheRoleSetting() throws Exception {
        User teacher = account("saved-teacher", "TEACHER");
        teacher.setCreatedAt(Timestamp.valueOf("2026-11-06 10:00:00"));
        teacher.setUpdatedAt(Timestamp.valueOf("2026-11-06 10:00:00"));
        int id = users.save(teacher);
        assertTrue(id > 0);
        assertEquals("TEACHER", users.findById(id).getRole());
    }

    @Test
    public void registersAndVerifiesAPendingStudent() throws Exception {
        User student = account("registered-student", "STUDENT");
        String code = "123456";
        int id = users.registerStudent(student, VerificationTokenUtil.hash(code), 10);
        assertEquals("PENDING", users.findById(id).getStatus());
        VerificationCodeDAO verification = new VerificationCodeDAO() {
            @Override
            protected Connection getDbConn() throws SQLException {
                return testConnection();
            }
        };
        assertEquals(
            VerificationCodeDAO.VerifyResult.VERIFIED,
            verification.verifyCode(id, code, VerificationTokenUtil.hash(code))
        );
        assertEquals("ACTIVE", users.findById(id).getStatus());
    }

    @Test
    public void linksGoogleIdentityAndCreatesAStudentUsingRoleId() throws Exception {
        GoogleAccountDTO existing = new GoogleAccountDTO(
            "google-admin-subject",
            "admin.schema@gmail.com",
            "Google Admin",
            true,
            null
        );
        User linked = users.resolveGoogleUser(existing, "unused-new-hash");
        assertEquals("schema-admin", linked.getUsername());
        assertEquals("ADMIN", linked.getRole());
        assertEquals(passwordHash, linked.getPassword());
        assertEquals(linked.getId(), users.resolveGoogleUser(existing, "unused-new-hash").getId());
        User created = users.resolveGoogleUser(
            new GoogleAccountDTO("google-new-subject", "new.schema@gmail.com", "Google Student", true, null),
            passwordHash
        );
        assertEquals("STUDENT", created.getRole());
        assertEquals("ACTIVE", created.getStatus());
        assertEquals(
            created.getId(),
            users
                .resolveGoogleUser(
                    new GoogleAccountDTO("google-new-subject", "new.schema@gmail.com", "Google Student", true, null),
                    passwordHash
                )
                .getId()
        );
    }

    @Test
    public void loadsAdminDashboardWithSubjectsInSettings() throws Exception {
        AdminDashboardDAO dashboard = new AdminDashboardDAO() {
            @Override
            protected Connection getDbConn() throws SQLException {
                return testConnection();
            }
        };
        AdminDashboardDTO stats = dashboard.loadStats();
        assertEquals(2, stats.getTotalUsers());
        assertEquals(1, stats.getActiveUsers());
        assertEquals(1, stats.getTotalSubjects());
        assertEquals(1, stats.getSubjectCategories());
    }

    private User account(String username, String role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@gmail.com");
        user.setPassword(passwordHash);
        user.setFullName("Schema Test");
        user.setRole(role);
        user.setStatus("ACTIVE");
        return user;
    }

    @Test
    public void profileWritesOnlyTheNameAndKeepsAccountIdentity() throws Exception {
        User before = users.findByUsername("schema-admin");
        new UserProfileService(users).updateFullName(before.getId(), "  Nguyễn Minh Anh  ");
        User after = users.findById(before.getId());
        assertEquals("Nguyễn Minh Anh", after.getFullName());
        assertEquals(before.getUsername(), after.getUsername());
        assertEquals(before.getEmail(), after.getEmail());
        assertEquals(before.getRole(), after.getRole());
        assertEquals(before.getPassword(), after.getPassword());
    }

    @Test
    public void passwordChangeWorksWithRealDaoAndRejectsTheOldPassword() throws Exception {
        SessionUtil sessions = new SessionUtil();
        AuthService service = new AuthService(users, sessions);
        AuthService.LoginResult first = service.login(new LoginRequestDTO("schema-admin", "Password1"));
        AuthService.LoginResult second = service.login(new LoginRequestDTO("schema-admin", "Password1"));
        service.changePassword(first.user().getId(), "Password1", "NewPass7", "NewPass7");
        assertNull(sessions.find(first.session().token()));
        assertNull(sessions.find(second.session().token()));
        try {
            service.login(new LoginRequestDTO("schema-admin", "Password1"));
            fail("Old password must fail");
        } catch (IllegalArgumentException expected) {
            assertEquals("Invalid username or password.", expected.getMessage());
        }
        assertEquals(
            AuthService.LoginStatus.ACTIVE,
            service.login(new LoginRequestDTO("schema-admin", "NewPass7")).status()
        );
    }
}
