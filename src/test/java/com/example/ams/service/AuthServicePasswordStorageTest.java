package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.PasswordResetDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.dto.LoginRequestDTO;
import com.example.ams.dto.RegisterRequestDTO;
import com.example.ams.dto.SessionDTO;
import com.example.ams.entity.User;
import com.example.ams.util.PasswordUtil;
import com.example.ams.util.SessionUtil;
import org.junit.Test;

// Kiểm tra mật khẩu trước khi lưu, không dùng database hoặc gửi email thật.
public class AuthServicePasswordStorageTest {

    @Test
    public void registrationSavesBcryptBeforeSendingVerification() throws Exception {
        StubUserDAO users = new StubUserDAO();
        AuthService service = service(users, new SessionUtil());
        RegisterRequestDTO request = new RegisterRequestDTO(
            "Example Student",
            "Student1",
            "student@gmail.com",
            "Password1",
            "Password1",
            null,
            null,
            true
        ); // CAPTCHA đang được tạm tắt.

        AuthService.RegistrationResult result = service.signUp(request);

        assertEquals(7, result.userId());
        assertTrue(result.emailSent());
        assertEquals("PENDING", users.user.getStatus());
        assertStoredPassword("Password1", users.user.getPassword());
    }

    @Test
    public void changePasswordSavesBcryptAndRevokesOldSessions() throws Exception {
        StubUserDAO users = new StubUserDAO();
        users.user = account("ACTIVE", PasswordUtil.hash("OldPassword1!"));
        SessionUtil sessions = new SessionUtil();
        SessionDTO oldSession = sessions.create(7);

        service(users, sessions).changePassword(7, "OldPassword1!", "NewPassword1!", "NewPassword1!");

        assertStoredPassword("NewPassword1!", users.updatedHash);
        assertFalse(PasswordUtil.matches("OldPassword1!", users.updatedHash));
        assertNull(sessions.find(oldSession.token()));
    }

    @Test
    public void successfulLegacyLoginUpgradesPasswordOnlyOnce() throws Exception {
        StubUserDAO users = new StubUserDAO();
        users.user = account("ACTIVE", "Password1");
        AuthService service = service(users, new SessionUtil());

        assertEquals(
            AuthService.LoginStatus.ACTIVE,
            service.login(new LoginRequestDTO("Student1", "Password1")).status()
        );
        assertStoredPassword("Password1", users.updatedHash);
        String firstHash = users.updatedHash;
        service.login(new LoginRequestDTO("Student1", "Password1"));

        assertEquals(1, users.upgradeCalls);
        assertEquals(firstHash, users.user.getPassword());
    }

    @Test
    public void pendingAccountIsUpgradedWithoutCreatingLoginSession() throws Exception {
        StubUserDAO users = new StubUserDAO();
        users.user = account("PENDING", "Password1");

        AuthService.LoginResult result = service(users, new SessionUtil()).login(
            new LoginRequestDTO("Student1", "Password1")
        );

        assertEquals(AuthService.LoginStatus.PENDING, result.status());
        assertNull(result.session());
        assertStoredPassword("Password1", users.updatedHash);
    }

    @Test
    public void pendingRecoveryUpgradesLegacyPassword() throws Exception {
        StubUserDAO users = new StubUserDAO();
        users.user = account("PENDING", "Password1");

        service(users, new SessionUtil()).recoverPending("Student1", "Password1");

        assertStoredPassword("Password1", users.updatedHash);
    }

    @Test
    public void incorrectPasswordNeverChangesStoredValue() throws Exception {
        StubUserDAO users = new StubUserDAO();
        users.user = account("ACTIVE", "Password1");
        try {
            service(users, new SessionUtil()).login(new LoginRequestDTO("Student1", "WrongPassword1"));
            fail("Expected rejection");
        } catch (IllegalArgumentException expected) {
            assertEquals("Invalid username or password.", expected.getMessage());
        }
        assertEquals(0, users.upgradeCalls);
        assertEquals("Password1", users.user.getPassword());
    }

    @Test
    public void concurrentPasswordChangeRejectsLegacyLogin() throws Exception {
        StubUserDAO users = new StubUserDAO();
        users.user = account("ACTIVE", "Password1");
        users.rejectUpgrade = true;
        try {
            service(users, new SessionUtil()).login(new LoginRequestDTO("Student1", "Password1"));
            fail("Expected rejection after concurrent change");
        } catch (IllegalArgumentException expected) {
            assertEquals("Account password changed. Please sign in again.", expected.getMessage());
        }
        assertNull(users.updatedHash);
    }

    private AuthService service(StubUserDAO users, SessionUtil sessions) {
        return new AuthService(users, sessions, new PasswordResetDAO(), (to, subject, body) -> {
            // Không gửi email trong kiểm thử; lúc này DAO đã nhận mật khẩu BCrypt.
            assertTrue(PasswordUtil.isBcryptHash(users.user.getPassword()));
        });
    }

    private void assertStoredPassword(String raw, String stored) {
        assertNotEquals(raw, stored);
        assertTrue(PasswordUtil.isBcryptHash(stored));
        assertTrue(PasswordUtil.matches(raw, stored));
    }

    private User account(String status, String password) {
        User user = new User();
        user.setId(7);
        user.setUsername("Student1");
        user.setEmail("student@gmail.com");
        user.setStatus(status);
        user.setRole("STUDENT");
        user.setPassword(password);
        return user;
    }

    private static class StubUserDAO extends UserDAO {

        private User user;
        private String updatedHash;
        private int upgradeCalls;
        private boolean rejectUpgrade;

        @Override
        public int registerStudent(User user, String tokenHash, int minutes) {
            this.user = user;
            user.setId(7);
            return 7;
        }

        @Override
        public User findByUsername(String username) {
            return user;
        }

        @Override
        public User findByUsernameOrEmail(String key) {
            return user;
        }

        @Override
        public User findById(int id) {
            return user;
        }

        @Override
        public void updatePassword(int id, String hash) {
            updatedHash = hash;
            user.setPassword(hash);
        }

        @Override
        public boolean updatePasswordIfCurrent(int id, String oldHash, String newHash) {
            if (!oldHash.equals(user.getPassword())) {
                return false;
            }
            updatePassword(id, newHash);
            return true;
        }

        @Override
        public boolean upgradeLegacyPassword(int id, String oldPassword, String hash) {
            upgradeCalls++;
            if (rejectUpgrade || !oldPassword.equals(user.getPassword())) {
                return false;
            }
            updatePassword(id, hash);
            return true;
        }
    }
}
