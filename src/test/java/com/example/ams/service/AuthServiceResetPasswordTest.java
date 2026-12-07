package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.PasswordResetDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.entity.User;
import com.example.ams.util.PasswordUtil;
import com.example.ams.util.SessionUtil;
import com.example.ams.util.VerificationTokenUtil;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;

public class AuthServiceResetPasswordTest {

    @Test
    public void codeSurvivesNewServiceAndIsConsumedWithPasswordChange() throws Exception {
        StubResetDAO codes = new StubResetDAO();
        StubUserDAO users = new StubUserDAO();
        codes.add("123456", LocalDateTime.now().plusMinutes(10));

        AuthService afterRestart = new AuthService(users, new SessionUtil(), codes);
        assertTrue(afterRestart.verifyResetCode("123456"));
        afterRestart.resetPassword("123456", "Password1", "Password1");

        assertNotEquals("Password1", codes.updatedPassword);
        assertTrue(PasswordUtil.matches("Password1", codes.updatedPassword));
        assertFalse(new AuthService(users, new SessionUtil(), codes).verifyResetCode("123456"));
    }

    @Test
    public void invalidOrExpiredCodeAndBadPasswordNeverUpdateAccount() throws Exception {
        StubResetDAO codes = new StubResetDAO();
        StubUserDAO users = new StubUserDAO();
        AuthService service = new AuthService(users, new SessionUtil(), codes);
        assertFalse(service.verifyResetCode(null));
        assertFalse(service.verifyResetCode("abc"));
        codes.add("654321", LocalDateTime.now().minusMinutes(1));
        assertFalse(service.verifyResetCode("654321"));

        codes.add("123456", LocalDateTime.now().plusMinutes(10));
        try {
            service.resetPassword("123456", "Password1", "Different1");
            fail("Mismatched passwords should fail");
        } catch (IllegalArgumentException expected) {
            assertEquals("Passwords do not match.", expected.getMessage());
        }
        assertNull(codes.updatedPassword);
        assertTrue(service.verifyResetCode("123456"));
    }

    @Test
    public void missingAccountIsRejectedBeforeGeneratingCode() throws Exception {
        StubResetDAO codes = new StubResetDAO();
        AuthService service = new AuthService(new StubUserDAO(), new SessionUtil(), codes);
        try {
            service.forgotPassword("missing@example.com");
            fail("Unregistered account should be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("Username or email address is not registered.", expected.getMessage());
        }
        assertEquals(0, codes.replaceCalls);
    }

    @Test
    public void requestSendsCodeThatAnotherServiceInstanceCanVerify() throws Exception {
        StubResetDAO codes = new StubResetDAO();
        StubUserDAO users = new StubUserDAO();
        AtomicReference<String> emailBody = new AtomicReference<>();
        AuthService service = new AuthService(users, new SessionUtil(), codes, (to, subject, body) -> {
            assertEquals("student@gmail.com", to);
            emailBody.set(body);
        });

        service.forgotPassword("STUDENT@GMAIL.COM");

        String code = emailBody.get().replaceFirst("(?s).*Your reset code is: ([0-9]{6}).*", "$1");
        assertTrue(VerificationTokenUtil.valid(code));
        assertEquals(1, codes.replaceCalls);
        assertTrue(new AuthService(users, new SessionUtil(), codes).verifyResetCode(code));
    }

    @Test
    public void failedEmailCancelsStoredCode() throws Exception {
        StubResetDAO codes = new StubResetDAO();
        AuthService service = new AuthService(new StubUserDAO(), new SessionUtil(), codes, (to, subject, body) -> {
            throw new Exception("SMTP failed");
        });

        try {
            service.forgotPassword("student");
            fail("Failed delivery should be reported");
        } catch (Exception expected) {
            assertEquals("SMTP failed", expected.getMessage());
        }
        assertEquals(1, codes.replaceCalls);
        assertTrue(codes.codes.isEmpty());
    }

    @Test
    public void accountCooldownDoesNotSendAnotherEmail() throws Exception {
        StubResetDAO codes = new StubResetDAO();
        AtomicReference<Integer> sent = new AtomicReference<>(0);
        AuthService service = new AuthService(new StubUserDAO(), new SessionUtil(), codes, (to, subject, body) ->
            sent.set(sent.get() + 1)
        );

        service.forgotPassword("student");
        codes.cooldown = true;
        service.forgotPassword("student");

        assertEquals(Integer.valueOf(1), sent.get());
        assertEquals(2, codes.replaceCalls);
    }

    private static final class StubUserDAO extends UserDAO {

        @Override
        public User findByUsernameOrEmail(String key) {
            if (!"student".equals(key) && !"student@gmail.com".equals(key)) return null;
            User user = new User();
            user.setId(7);
            user.setEmail("student@gmail.com");
            return user;
        }
    }

    private static final class StubResetDAO extends PasswordResetDAO {

        private final Map<String, LocalDateTime> codes = new HashMap<>();
        private int replaceCalls;
        private String updatedPassword;
        private String lastHash;
        private boolean cooldown;

        private void add(String code, LocalDateTime expiresAt) {
            codes.put(VerificationTokenUtil.hash(code), expiresAt);
        }

        @Override
        public int replaceCode(int userId, String codeHash, int minutes) {
            replaceCalls++;
            if (cooldown) return -1;
            codes.clear();
            codes.put(codeHash, LocalDateTime.now().plusMinutes(minutes));
            lastHash = codeHash;
            return replaceCalls;
        }

        @Override
        public void cancelCode(int codeId) {
            codes.remove(lastHash);
        }

        @Override
        public boolean isValid(String codeHash) {
            LocalDateTime expires = codes.get(codeHash);
            return expires != null && expires.isAfter(LocalDateTime.now());
        }

        @Override
        public Integer consumeCode(String codeHash, String passwordHash) {
            if (!isValid(codeHash)) return null;
            codes.remove(codeHash);
            updatedPassword = passwordHash;
            return 7;
        }
    }
}
