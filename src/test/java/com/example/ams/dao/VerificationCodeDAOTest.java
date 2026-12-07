package com.example.ams.dao;

import static org.junit.Assert.*;

import com.example.ams.util.VerificationTokenUtil;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;

public class VerificationCodeDAOTest {

    @Test
    public void acceptsCodeWhenDatabaseSaysValidDespiteJdbcTimezoneShift() throws Exception {
        Fixture fixture = new Fixture(true, false);
        assertEquals(VerificationCodeDAO.VerifyResult.VERIFIED, fixture.verify());
        assertEquals(2, fixture.updates.get());
        assertTrue(fixture.committed.get());
    }

    @Test
    public void expiredCodeDoesNotActivateAccount() throws Exception {
        Fixture fixture = new Fixture(false, false);
        assertEquals(VerificationCodeDAO.VerifyResult.EXPIRED, fixture.verify());
        assertEquals(0, fixture.updates.get());
        assertFalse(fixture.committed.get());
    }

    @Test
    public void usedCodeDoesNotActivateAccount() throws Exception {
        Fixture fixture = new Fixture(true, true);
        assertEquals(VerificationCodeDAO.VerifyResult.EXPIRED, fixture.verify());
        assertEquals(0, fixture.updates.get());
    }

    private static final class Fixture {

        private final AtomicInteger updates = new AtomicInteger();
        private final AtomicBoolean committed = new AtomicBoolean();
        private final VerificationCodeDAO dao;

        private Fixture(boolean unexpired, boolean used) {
            Connection connection = (Connection) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { Connection.class },
                (proxy, method, args) ->
                    switch (method.getName()) {
                        case "prepareStatement" -> statement((String) args[0], unexpired, used);
                        case "commit" -> {
                            committed.set(true);
                            yield null;
                        }
                        default -> null;
                    }
            );
            dao = new VerificationCodeDAO() {
                @Override
                protected Connection getDbConn() {
                    return connection;
                }
            };
        }

        private PreparedStatement statement(String sql, boolean unexpired, boolean used) {
            return (PreparedStatement) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { PreparedStatement.class },
                (proxy, method, args) ->
                    switch (method.getName()) {
                        case "executeQuery" -> sql.contains("FROM users")
                            ? result(Map.of("email", "student@gmail.com", "status", "PENDING", "role", "STUDENT"))
                            : result(
                                  Map.of(
                                      "verification_code_id",
                                      10001,
                                      "code",
                                      VerificationTokenUtil.hash("123456"),
                                      "is_used",
                                      used,
                                      "unexpired",
                                      unexpired,
                                      "remaining_millis",
                                      600_000L,
                                      // Simulates UTC timestamp being interpreted in Asia/Saigon by JDBC.
                                      "expires_at",
                                      Timestamp.from(Instant.now().minusSeconds(7 * 3600))
                                  )
                              );
                        case "executeUpdate" -> {
                            updates.incrementAndGet();
                            yield 1;
                        }
                        default -> null;
                    }
            );
        }

        private ResultSet result(Map<String, Object> values) {
            AtomicBoolean read = new AtomicBoolean();
            return (ResultSet) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[] { ResultSet.class },
                (proxy, method, args) ->
                    switch (method.getName()) {
                        case "next" -> !read.getAndSet(true);
                        case "getInt", "getString", "getBoolean", "getLong", "getTimestamp" -> values.get(args[0]);
                        default -> null;
                    }
            );
        }

        private VerificationCodeDAO.VerifyResult verify() throws Exception {
            return dao.verifyCode(7, "123456", VerificationTokenUtil.hash("123456"));
        }
    }
}
