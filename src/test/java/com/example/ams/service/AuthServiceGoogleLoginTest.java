package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.UserDAO;
import com.example.ams.dto.GoogleAccountDTO;
import com.example.ams.dto.LoginRequestDTO;
import com.example.ams.entity.User;
import com.example.ams.util.PasswordUtil;
import com.example.ams.util.SessionUtil;
import org.junit.Test;

public class AuthServiceGoogleLoginTest {

    private GoogleAccountDTO profile() {
        return new GoogleAccountDTO("subject-123", "aa@gmail.com", "Student", true, "");
    }

    @Test
    public void existingGoogleLoginKeepsUsernamePasswordRoleAndId() throws Exception {
        StubUserDAO users = new StubUserDAO("ACTIVE");
        String oldPassword = users.user.getPassword();
        AuthService service = new AuthService(users, new SessionUtil());
        AuthService.LoginResult result = service.loginWithGoogle(profile());
        assertEquals(AuthService.LoginStatus.ACTIVE, result.status());
        assertEquals(7, result.user().getId());
        assertEquals("aa", result.user().getUsername());
        assertEquals("STUDENT", result.user().getRole());
        assertEquals(oldPassword, users.user.getPassword());
        assertEquals(AuthService.LoginStatus.ACTIVE, service.login(new LoginRequestDTO("aa", "Huy@123")).status());
    }

    @Test
    public void inactiveStatusesNeverReceiveSession() throws Exception {
        for (String status : new String[] { "PENDING", "LOCKED", "INACTIVE" }) {
            AuthService service = new AuthService(new StubUserDAO(status), new SessionUtil());
            AuthService.LoginResult result = service.loginWithGoogle(profile());
            assertEquals(status, result.status().name());
            assertNull(result.session());
        }
    }

    @Test
    public void unverifiedAndThirdPartyEmailCannotAutoLink() throws Exception {
        StubUserDAO users = new StubUserDAO("ACTIVE");
        AuthService service = new AuthService(users, new SessionUtil());
        for (GoogleAccountDTO profile : new GoogleAccountDTO[] {
            new GoogleAccountDTO("subject", "aa@gmail.com", "Student", false, ""),
            new GoogleAccountDTO("subject", "aa@example.com", "Student", true, ""),
            new GoogleAccountDTO("subject", "aa@example.com", "Student", true, "different-domain.com"),
        }) {
            try {
                service.loginWithGoogle(profile);
                fail("Expected rejection");
            } catch (IllegalArgumentException expected) {
                assertNotNull(expected.getMessage());
            }
        }
        assertEquals(0, users.resolveCalls);
    }

    private static class StubUserDAO extends UserDAO {

        private final User user = new User();
        private int resolveCalls;

        StubUserDAO(String status) {
            user.setId(7);
            user.setUsername("aa");
            user.setEmail("aa@gmail.com");
            user.setRole("STUDENT");
            user.setStatus(status);
            user.setPassword(PasswordUtil.hash("Huy@123"));
        }

        @Override
        public User resolveGoogleUser(GoogleAccountDTO profile, String randomPasswordHash) {
            assertEquals("aa@gmail.com", profile.email());
            assertTrue(PasswordUtil.isBcryptHash(randomPasswordHash));
            resolveCalls++;
            return user;
        }

        @Override
        public User findByUsername(String username) {
            return user;
        }
    }
}
