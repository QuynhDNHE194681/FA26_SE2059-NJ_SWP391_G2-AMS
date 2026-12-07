/**
 * Tạo và đối chiếu CAPTCHA cho biểu mẫu đăng ký.
 * <p>
 * Tổng quan: generate sinh chuỗi sáu ký tự ngẫu nhiên; validate đối chiếu
 * giá trị người dùng nhập với giá trị đã tạo.
 */
package com.example.ams.util;

import java.security.SecureRandom;

public final class CaptchaUtil {

    private static final String CH = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final SecureRandom R = new SecureRandom();

    // Ngăn khởi tạo lớp tiện ích CAPTCHA.

    private CaptchaUtil() {}

    /**
     * Sinh chuỗi CAPTCHA.
     *
     * Các phần xử lý trong hàm:
     * - Chọn ngẫu nhiên từng ký tự từ tập cho phép.
     * - Ghép và trả chuỗi CAPTCHA.
     */
    public static String generate() {
        //AuthFormUtil.java.newCaptcha()-->
        //--> AuthFormUtil.java.newCaptcha()
        StringBuilder captcha = new StringBuilder(6);
        for (int index = 0; index < 6; index++) {
            int characterIndex = R.nextInt(CH.length());
            char character = CH.charAt(characterIndex);
            captcha.append(character);
        }
        return captcha.toString();
    }

    /**
     * Đối chiếu CAPTCHA nhập với CAPTCHA máy chủ.
     *
     * Các phần xử lý trong hàm:
     * - Thiếu một trong hai giá trị thì trả false.
     * - So sánh hai giá trị và trả kết quả.
     */
    public static boolean validate(String expected, String input) {
        //AuthService.java.signUp()-->
        //RegisterRequestDTO.java-->
        //--> AuthService.java.signUp()
        if (expected == null) {
            return false;
        }
        return expected.equals(input);
    }
}
