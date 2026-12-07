package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.PasswordResetDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.util.PasswordUtil;
import com.example.ams.util.SessionUtil;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.After;
import org.junit.Assume;
import org.junit.Before;
import org.junit.Test;

// Chỉ dùng PostgreSQL kiểm thử riêng, tuyệt đối không đọc thông tin kết nối từ application.properties.
public class AuthServiceResetLimitIntegrationTest {

    private static final String LIMIT_MESSAGE =
        "You can request a password reset code only twice within 24 hours. Please try again later.";
    private String url;
    private String schema;
    private final AtomicInteger sentEmails = new AtomicInteger();
    private final List<String> deliveredCodes = Collections.synchronizedList(new ArrayList<>());
    private boolean failEmail;

    @Before
    public void setUp() throws Exception {
        url = System.getProperty("reset.test.db.url");
        Assume.assumeTrue(url != null);
        assertEquals("jdbc:postgresql://127.0.0.1:55439/postgres", url);
        schema = "password_reset_limit_test_" + System.nanoTime();
        try (
            Connection connection = DriverManager.getConnection(url, "postgres", "");
            Statement statement = connection.createStatement()
        ) {
            statement.execute("CREATE SCHEMA " + schema);
            statement.execute("SET search_path TO " + schema);
            statement.execute(Files.readString(Path.of("src/main/database/schema.sql")));
            statement.execute(
                "INSERT INTO users(user_id,username,email,password,full_name,role,status) VALUES " +
                    "(1,'pending-student','pending@gmail.com','Initial1','Pending Student','STUDENT','PENDING')," +
                    "(2,'active-student','active@gmail.com','Initial1','Active Student','STUDENT','ACTIVE')"
            );
        }
    }

    @After
    public void tearDown() throws Exception {
        if (schema != null && schema.matches("password_reset_limit_test_[0-9]+")) {
            try (
                Connection connection = DriverManager.getConnection(url, "postgres", "");
                Statement statement = connection.createStatement()
            ) {
                statement.execute("DROP SCHEMA " + schema + " CASCADE");
            }
        }
    }

    @Test
    public void pendingUserCanResetButThirdCodeIsRejectedAcrossServiceInstances() throws Exception {
        AuthService service = newService();
        service.forgotPassword("pending-student");
        service.resetPassword(deliveredCodes.get(0), "NewPassword1", "NewPassword1");

        assertEquals("PENDING", text("SELECT status FROM users WHERE user_id=1"));
        assertTrue(PasswordUtil.matches("NewPassword1", text("SELECT password FROM users WHERE user_id=1")));
        ageLatestCode();

        newService().forgotPassword("PENDING@GMAIL.COM");
        String secondCode = deliveredCodes.get(1);
        expectLimit(newService(), "pending-student");

        assertEquals(2, sentEmails.get());
        assertEquals(2, count("SELECT COUNT(*) FROM verification_codes WHERE user_id=1"));
        assertTrue(newService().verifyResetCode(secondCode));
    }

    @Test
    public void cooldownDoesNotUseAnotherDailySlot() throws Exception {
        AuthService service = newService();
        service.forgotPassword("pending-student");
        service.forgotPassword("pending-student");
        assertEquals(1, sentEmails.get());
        assertEquals(1, count("SELECT COUNT(*) FROM verification_codes"));

        ageLatestCode();
        service.forgotPassword("pending-student");
        expectLimit(service, "pending-student");
        assertEquals(2, sentEmails.get());
    }

    @Test
    public void expiredUsedAndFailedCodesStillCountTowardsLimit() throws Exception {
        execute(
            "INSERT INTO verification_codes(user_id,code,purpose,is_used,created_at,expires_at) VALUES " +
                "(1,'old-reset','PASSWORD_RESET',true,clock_timestamp()-interval '2 hours',clock_timestamp()-interval '1 hour')," +
                "(1,'failed-reset','PASSWORD_RESET_FAILED',true,clock_timestamp()-interval '1 hour',clock_timestamp())," +
                "(1,'email-verify','EMAIL_VERIFY',false,clock_timestamp(),clock_timestamp()+interval '10 minutes')"
        );

        expectLimit(newService(), "pending-student");
        assertEquals(0, sentEmails.get());
        assertEquals(3, count("SELECT COUNT(*) FROM verification_codes"));
    }

    @Test
    public void oldRequestsAndRegistrationCodesDoNotBlockNewResetCode() throws Exception {
        execute(
            "INSERT INTO verification_codes(user_id,code,purpose,is_used,created_at,expires_at) VALUES " +
                "(1,'old-reset','PASSWORD_RESET',true,clock_timestamp()-interval '25 hours',clock_timestamp()-interval '24 hours')," +
                "(1,'old-failed','PASSWORD_RESET_FAILED',true,clock_timestamp()-interval '25 hours',clock_timestamp()-interval '24 hours')," +
                "(1,'verify-one','EMAIL_VERIFY',false,clock_timestamp(),clock_timestamp()+interval '10 minutes')," +
                "(1,'verify-two','EMAIL_VERIFY',true,clock_timestamp(),clock_timestamp()+interval '10 minutes')"
        );

        newService().forgotPassword("pending-student");

        assertEquals(1, sentEmails.get());
        assertTrue(newService().verifyResetCode(deliveredCodes.get(0)));
    }

    @Test
    public void oneAccountReachingLimitDoesNotBlockAnotherAccount() throws Exception {
        execute(
            "INSERT INTO verification_codes(user_id,code,purpose,created_at,expires_at) VALUES " +
                "(1,'first-reset','PASSWORD_RESET',clock_timestamp()-interval '2 hours',clock_timestamp())," +
                "(1,'second-reset','PASSWORD_RESET',clock_timestamp()-interval '1 hour',clock_timestamp())"
        );

        newService().forgotPassword("active-student");
        expectLimit(newService(), "pending-student");

        assertEquals(1, sentEmails.get());
        assertEquals(1, count("SELECT COUNT(*) FROM verification_codes WHERE user_id=2"));
        assertEquals("ACTIVE", text("SELECT status FROM users WHERE user_id=2"));
    }

    @Test
    public void failedEmailCountsAndCannotBypassCooldown() throws Exception {
        failEmail = true;
        AuthService service = newService();
        expectEmailFailure(service);
        service.forgotPassword("pending-student");
        assertEquals(1, sentEmails.get());

        ageLatestCode();
        expectEmailFailure(newService());
        expectLimit(newService(), "pending-student");

        assertEquals(2, sentEmails.get());
        assertEquals(2, count("SELECT COUNT(*) FROM verification_codes WHERE purpose='PASSWORD_RESET_FAILED'"));
    }

    @Test
    public void concurrentRequestsCannotBothTakeLastDailySlot() throws Exception {
        execute(
            "INSERT INTO verification_codes(user_id,code,purpose,created_at,expires_at) VALUES " +
                "(1,'first-reset','PASSWORD_RESET',clock_timestamp()-interval '2 hours',clock_timestamp())"
        );
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> first = executor.submit(() -> requestWhenReleased(start));
            Future<Boolean> second = executor.submit(() -> requestWhenReleased(start));
            start.countDown();
            boolean firstAllowed = first.get(10, TimeUnit.SECONDS);
            boolean secondAllowed = second.get(10, TimeUnit.SECONDS);

            assertNotEquals(firstAllowed, secondAllowed);
            assertEquals(1, sentEmails.get());
            assertEquals(2, count("SELECT COUNT(*) FROM verification_codes WHERE user_id=1"));
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        }
    }

    private boolean requestWhenReleased(CountDownLatch start) throws Exception {
        assertTrue(start.await(10, TimeUnit.SECONDS));
        try {
            newService().forgotPassword("pending-student");
            return true;
        } catch (IllegalArgumentException expected) {
            assertEquals(LIMIT_MESSAGE, expected.getMessage());
            return false;
        }
    }

    private AuthService newService() {
        UserDAO users = new UserDAO() {
            @Override
            protected Connection getDbConn() throws SQLException {
                return connection();
            }
        };
        PasswordResetDAO codes = new PasswordResetDAO() {
            @Override
            protected Connection getDbConn() throws SQLException {
                return connection();
            }
        };
        return new AuthService(users, new SessionUtil(), codes, (to, subject, body) -> {
            sentEmails.incrementAndGet();
            if (failEmail) {
                throw new Exception("SMTP test failure");
            }
            String code = body.replaceFirst("(?s).*Your reset code is: ([0-9]{6}).*", "$1");
            deliveredCodes.add(code);
        });
    }

    private Connection connection() throws SQLException {
        return DriverManager.getConnection(url + "?currentSchema=" + schema, "postgres", "");
    }

    private void ageLatestCode() throws Exception {
        execute(
            "UPDATE verification_codes SET created_at=clock_timestamp()-interval '61 seconds' " +
                "WHERE verification_code_id=(SELECT MAX(verification_code_id) FROM verification_codes)"
        );
    }

    private void expectLimit(AuthService service, String identifier) throws Exception {
        try {
            service.forgotPassword(identifier);
            fail("A third reset code within 24 hours must be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals(LIMIT_MESSAGE, expected.getMessage());
        }
    }

    private void expectEmailFailure(AuthService service) throws Exception {
        try {
            service.forgotPassword("pending-student");
            fail("The test email sender must fail");
        } catch (Exception expected) {
            assertEquals("SMTP test failure", expected.getMessage());
        }
    }

    private void execute(String sql) throws Exception {
        try (Connection connection = connection(); Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private int count(String sql) throws Exception {
        return Integer.parseInt(text(sql));
    }

    private String text(String sql) throws Exception {
        try (
            Connection connection = connection();
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(sql)
        ) {
            assertTrue(result.next());
            return result.getString(1);
        }
    }
}
