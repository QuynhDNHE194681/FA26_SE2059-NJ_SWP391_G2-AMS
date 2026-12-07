/**
 * Kiểm thử quy tắc kiểm tra biểu mẫu tài khoản hiện có.
 *
 * Tổng quan: validatesUsername kiểm tra tên đăng nhập; validatesPassword
 * kiểm tra mật khẩu hợp lệ và không hợp lệ.
 */
package com.example.ams;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.ams.util.ValidationUtil;
import org.junit.Test;

public class ValidationUtilTest {

    // Kiểm tra tên đăng nhập hợp lệ và ký tự không được phép.

    @Test
    public void validatesUsername() {
        assertTrue(ValidationUtil.username("student_01"));

        assertFalse(ValidationUtil.username("a-b"));
    }

    // Kiểm tra mật khẩu đáp ứng và không đáp ứng quy tắc.

    @Test
    public void validatesPassword() {
        assertTrue(ValidationUtil.password("Password1!"));

        assertFalse(ValidationUtil.password("password"));
    }
}
