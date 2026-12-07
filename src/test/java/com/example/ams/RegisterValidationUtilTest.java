/**
 * Kiểm thử dữ liệu đăng ký và mã xác minh email.
 *
 * Tổng quan: các hàm test kiểm tra họ tên, tên đăng nhập, Gmail, mật khẩu
 * và tính ngẫu nhiên, định dạng, giá trị băm của mã xác minh.
 */
package com.example.ams;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.example.ams.util.RegisterValidationUtil;
import com.example.ams.util.VerificationTokenUtil;
import org.junit.Test;

public class RegisterValidationUtilTest {

    // Kiểm tra họ tên tiếng Việt, giá trị rỗng và giới hạn độ dài.

    @Test
    public void validatesFullName() {
        assertTrue(RegisterValidationUtil.fullName(" Nguyễn Văn Huy "));
        assertFalse(RegisterValidationUtil.fullName("   "));
        assertFalse(RegisterValidationUtil.fullName("a".repeat(101)));
    }

    // Kiểm tra quy tắc tên đăng nhập và định dạng địa chỉ Gmail.

    @Test
    public void validatesUsernameAndGmail() {
        assertTrue(RegisterValidationUtil.username("Huy123"));
        assertFalse(RegisterValidationUtil.username("Huy_123"));
        assertFalse(RegisterValidationUtil.username("hu"));
        assertTrue(RegisterValidationUtil.gmail("huy.test+ams@gmail.com"));
        assertFalse(RegisterValidationUtil.gmail("huy@gmail.com.attacker.org"));
        assertFalse(RegisterValidationUtil.gmail("huy@outlook.com"));
    }

    // Kiểm tra quy tắc mật khẩu và giới hạn số byte mà BCrypt chấp nhận.

    @Test
    public void validatesPassword() {
        assertTrue(RegisterValidationUtil.password("Password1"));
        assertFalse(RegisterValidationUtil.password("Huy@123"));
        assertTrue(RegisterValidationUtil.password("Huy@1234"));
        assertTrue(RegisterValidationUtil.password("Aa1" + "x".repeat(29)));
        assertFalse(RegisterValidationUtil.password("Aa1" + "x".repeat(30)));
        assertFalse(RegisterValidationUtil.password("password1"));
        assertFalse(RegisterValidationUtil.password("PASSWORD1"));
        assertFalse(RegisterValidationUtil.password("Password"));
        assertFalse(RegisterValidationUtil.password("P1" + "é".repeat(31)));
    }

    // Kiểm tra mã ngẫu nhiên khác nhau và giá trị băm dài 20 ký tự.

    @Test
    public void createsIndependentTokens() {
        String first = VerificationTokenUtil.generate();
        String second = VerificationTokenUtil.generate();
        assertTrue(VerificationTokenUtil.valid(first));
        assertTrue(VerificationTokenUtil.valid(second));
        assertNotEquals(first, second);
        assertEquals(6, first.length());
        assertEquals(20, VerificationTokenUtil.hash(first).length());
        assertNotEquals(first, VerificationTokenUtil.hash(first));
        assertNotEquals(VerificationTokenUtil.hash(first), VerificationTokenUtil.hash(second));
    }
}
