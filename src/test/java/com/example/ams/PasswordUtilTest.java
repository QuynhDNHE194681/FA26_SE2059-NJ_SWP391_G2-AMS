/**
 * Kiểm tra BCrypt và khả năng xác thực mật khẩu cũ để nâng cấp dữ liệu.
 */
package com.example.ams;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.ams.util.PasswordUtil;
import org.junit.Test;

public class PasswordUtilTest {

    // Chỉ hỗ trợ nguyên văn cho tài khoản cũ, để Service nâng cấp sang BCrypt sau đăng nhập đúng.

    @Test
    public void matchesPlaintextPassword() {
        assertTrue(PasswordUtil.matches("Password1", "Password1"));
        assertFalse(PasswordUtil.matches("WrongPass1", "Password1"));
    }

    // Kiểm tra tài khoản cũ dùng BCrypt vẫn đăng nhập bình thường.

    @Test
    public void matchesBcryptPassword() {
        String stored = PasswordUtil.hash("Password1");
        assertTrue(PasswordUtil.matches("Password1", stored));
        assertFalse(PasswordUtil.matches("WrongPass1", stored));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsPasswordsOverBcryptByteLimit() {
        PasswordUtil.hash("Abc1" + "ế".repeat(24));
    }

    @Test
    public void repeatedHashesHaveDifferentSalts() {
        String first = PasswordUtil.hash("Password1");
        String second = PasswordUtil.hash("Password1");
        org.junit.Assert.assertNotEquals(first, second);
        assertTrue(PasswordUtil.matches("Password1", first));
        assertTrue(PasswordUtil.matches("Password1", second));
    }

    @Test
    public void loginRejectsExtraBytesBeyondBcryptLimit() {
        String raw = "a".repeat(72);
        String stored = PasswordUtil.hash(raw);
        assertTrue(PasswordUtil.matches(raw, stored));
        assertFalse(PasswordUtil.matches(raw + "x", stored));
    }
}
