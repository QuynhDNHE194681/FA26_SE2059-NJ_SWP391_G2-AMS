/**
 * Kiểm tra dữ liệu đầu vào cho các biểu mẫu tài khoản hiện có.
 *
 * Tổng quan: username, gmail và password kiểm tra định dạng tương ứng;
 * required kiểm tra một giá trị bắt buộc có nội dung.
 */
package com.example.ams.util;

import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern USER = Pattern.compile("^[a-zA-Z0-9_]{3,50}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@gmail\\.com$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PW = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*]).{8,32}$");

    // Ngăn khởi tạo lớp tiện ích kiểm tra dữ liệu.

    private ValidationUtil() {}

    // Kiểm tra định dạng tên đăng nhập theo biểu thức đã khai báo.

    public static boolean username(String s) {
        return s != null && USER.matcher(s).matches();
    }

    // Kiểm tra định dạng địa chỉ Gmail.

    public static boolean gmail(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }

    // Kiểm tra quy tắc mật khẩu của biểu mẫu hiện có.

    public static boolean password(String s) {
        return s != null && PW.matcher(s).matches();
    }

    // Kiểm tra chuỗi bắt buộc không rỗng hoặc chỉ chứa khoảng trắng.

    public static boolean required(String s) {
        return s != null && !s.isBlank();
    }
}
