package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.UserDAO;
import com.example.ams.dto.UserProfileDTO;
import com.example.ams.entity.User;
import java.sql.Timestamp;
import org.junit.Test;

public class UserProfileServiceTest {

    @Test
    public void savesOnlyTheNormalizedNameAndReturnsSafeFields() throws Exception {
        StubUsers users = new StubUsers();
        UserProfileDTO result = new UserProfileService(users).updateFullName(7, "  Nguyễn Minh Anh  ");
        assertEquals("Nguyễn Minh Anh", result.getFullName());
        assertEquals("MA", result.getInitials());
        assertEquals("expert1", result.getUsername());
        assertEquals("expert1@gmail.com", result.getEmail());
        assertEquals("EXPERT", result.getRole());
        assertEquals("private-hash", users.user.getPassword());
        assertEquals(1, users.updates);
        for (java.lang.reflect.Field field : UserProfileDTO.class.getDeclaredFields()) {
            assertFalse(field.getName().toLowerCase().contains("password"));
        }
    }

    @Test
    public void invalidNamesNeverWriteToDatabase() throws Exception {
        StubUsers users = new StubUsers();
        for (String name : new String[] { null, "", "   ", "X".repeat(101), "A\nB" }) {
            try {
                new UserProfileService(users).updateFullName(7, name);
                fail("Expected invalid name");
            } catch (AccountValidationException expected) {
                assertEquals("fullName", expected.getField());
            }
        }
        assertEquals(0, users.updates);
    }

    @Test
    public void missingOrInactiveAccountsCannotBeUpdated() throws Exception {
        for (String status : new String[] { "INACTIVE", "PENDING", "LOCKED" }) {
            StubUsers users = new StubUsers();
            users.user.setStatus(status);
            try {
                new UserProfileService(users).updateFullName(7, "New Name");
                fail("Expected inactive account rejection");
            } catch (IllegalStateException expected) {
                assertEquals(0, users.updates);
            }
        }
        StubUsers users = new StubUsers();
        users.user = null;
        try {
            new UserProfileService(users).getProfile(7);
            fail("Expected missing account rejection");
        } catch (IllegalStateException expected) {
            assertEquals(0, users.updates);
        }
    }

    private static class StubUsers extends UserDAO {

        private User user = new User();
        private int updates;

        StubUsers() {
            user.setId(7);
            user.setUsername("expert1");
            user.setEmail("expert1@gmail.com");
            user.setRole("EXPERT");
            user.setStatus("ACTIVE");
            user.setPassword("private-hash");
            user.setFullName("Original Name");
            user.setCreatedAt(Timestamp.valueOf("2026-10-22 10:00:00"));
            user.setUpdatedAt(user.getCreatedAt());
        }

        @Override
        public User findById(int id) {
            return user;
        }

        @Override
        public boolean updateFullName(int id, String name) {
            assertEquals(7, id);
            updates++;
            user.setFullName(name);
            user.setUpdatedAt(Timestamp.valueOf("2026-11-07 10:00:00"));
            return true;
        }
    }
}
