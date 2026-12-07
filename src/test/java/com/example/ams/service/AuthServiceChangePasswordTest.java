package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.UserDAO;
import com.example.ams.dto.SessionDTO;
import com.example.ams.entity.User;
import com.example.ams.util.PasswordUtil;
import com.example.ams.util.SessionUtil;
import org.junit.Test;

public class AuthServiceChangePasswordTest {

    @Test
    public void savesBcryptAndRevokesEverySessionForOnlyThisAccount() throws Exception {
        StubUsers users = new StubUsers();
        SessionUtil sessions = new SessionUtil();
        SessionDTO first = sessions.create(7);
        SessionDTO second = sessions.create(7);
        SessionDTO other = sessions.create(8);
        new AuthService(users, sessions).changePassword(7, "Expert@123", "NewPass7", "NewPass7");
        assertTrue(PasswordUtil.isBcryptHash(users.user.getPassword()));
        assertTrue(PasswordUtil.matches("NewPass7", users.user.getPassword()));
        assertFalse(PasswordUtil.matches("Expert@123", users.user.getPassword()));
        assertNull(sessions.find(first.token()));
        assertNull(sessions.find(second.token()));
        assertNotNull(sessions.find(other.token()));
        assertEquals(1, users.updates);
    }

    @Test
    public void invalidInputsDoNotWriteOrRevokeSessions() throws Exception {
        StubUsers users = new StubUsers();
        SessionUtil sessions = new SessionUtil();
        SessionDTO old = sessions.create(7);
        AuthService service = new AuthService(users, sessions);
        reject(service, null, "NewPass7", "NewPass7", "currentPassword");
        reject(service, "wrong", "NewPass7", "NewPass7", "currentPassword");
        reject(service, "Expert@123", "weak", "weak", "newPassword");
        reject(service, "Expert@123", "Expert@123", "Expert@123", "newPassword");
        reject(service, "Expert@123", "NewPass7", null, "confirmPassword");
        reject(service, "Expert@123", "NewPass7", "mismatch", "confirmPassword");
        assertEquals(0, users.updates);
        assertNotNull(sessions.find(old.token()));
    }

    @Test
    public void concurrentChangesCannotOverwriteANewerPassword() throws Exception {
        StubUsers users = new StubUsers();
        users.rejectUpdate = true;
        SessionUtil sessions = new SessionUtil();
        SessionDTO old = sessions.create(7);
        reject(new AuthService(users, sessions), "Expert@123", "NewPass7", "NewPass7", "currentPassword");
        assertEquals(0, users.updates);
        assertNotNull(sessions.find(old.token()));
    }

    @Test
    public void inactiveAccountsCannotChangePasswords() throws Exception {
        StubUsers users = new StubUsers();
        users.user.setStatus("INACTIVE");
        try {
            new AuthService(users, new SessionUtil()).changePassword(7, "Expert@123", "NewPass7", "NewPass7");
            fail("Expected inactive account rejection");
        } catch (IllegalStateException expected) {
            assertEquals(0, users.updates);
        }
    }

    private void reject(
        AuthService service,
        String current,
        String next,
        String confirm,
        String field
    ) throws Exception {
        try {
            service.changePassword(7, current, next, confirm);
            fail("Expected invalid password input");
        } catch (AccountValidationException expected) {
            assertEquals(field, expected.getField());
        }
    }

    private static class StubUsers extends UserDAO {

        private final User user = new User();
        private int updates;
        private boolean rejectUpdate;

        StubUsers() {
            user.setId(7);
            user.setStatus("ACTIVE");
            user.setPassword(PasswordUtil.hash("Expert@123"));
        }

        @Override
        public User findById(int id) {
            return user;
        }

        @Override
        public boolean updatePasswordIfCurrent(int id, String expected, String changed) {
            if (rejectUpdate || !user.getPassword().equals(expected)) {
                return false;
            }
            updates++;
            user.setPassword(changed);
            return true;
        }
    }
}
