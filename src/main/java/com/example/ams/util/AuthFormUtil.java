/**
 * Bao ve bieu mau xac thuc bang ma CSRF va CAPTCHA luu trong phien
 * <p>
 * Tong quan: csrf tao ma cho phien; validCsrf kiem tra ma gui len; newCaptcha
 * tao CAPTCHA moi; consumeCaptcha doc va xoa CAPTCHA sau mot lan su dung
 */
package com.example.ams.util;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

// Quan ly ma CSRF va CAPTCHA trong HttpSession
public final class AuthFormUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    // Ngan khoi tao lop tien ich

    private AuthFormUtil() {}

    /**
     * Lay hoac tao ma CSRF cua session
     *
     * Cac phan xu ly trong ham
     * - Khoa session, doc token hien co
     * - Chua co thi sinh 32 byte ngau nhien, ma hoa Base64 va luu; tra token
     */
    // author: HuyLQ
    public static String csrf(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute("csrfToken");
            if (token == null) {
                // Tao ma kho doan, doc lap voi ma xac minh email sau chu so
                byte[] bytes = new byte[32];
                RANDOM.nextBytes(bytes);
                token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                session.setAttribute("csrfToken", token);
            }
            return token;
        }
    }

    /**
     * Doi chieu CSRF gui len voi session
     *
     * Cac phan xu ly trong ham
     * - Thieu session, input hoac token luu thi tra false
     * - Doi hai chuoi thanh byte va so sanh bang MessageDigest.isEqual()
     */
    // author: HuyLQ
    public static boolean validCsrf(HttpSession session, String input) {
        if (session == null || input == null) {
            return false;
        }
        String expected = (String) session.getAttribute("csrfToken");
        if (expected == null) {
            return false;
        }
        byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
        byte[] inputBytes = input.getBytes(StandardCharsets.UTF_8);
        boolean matches = MessageDigest.isEqual(expectedBytes, inputBytes);
        return matches;
    }

    /**
     * Tao CAPTCHA moi co thoi han nam phut
     *
     * Cac phan xu ly trong ham
     * - Khoa session, sinh CAPTCHA bang CaptchaUtil
     * - Luu gia tri, thoi han va tra CAPTCHA moi
     */
    // author: HuyLQ
    public static String newCaptcha(HttpSession session) {
        synchronized (session) {
            // Sinh gia tri CAPTCHA moi bang CaptchaUtil
            String value = CaptchaUtil.generate();
            session.setAttribute("captcha", value);
            session.setAttribute("captchaExpires", System.currentTimeMillis() + 300_000L);
            return value;
        }
    }

    /**
     * Lay CAPTCHA mot lan tu session
     *
     * Cac phan xu ly trong ham
     * - Khoa session, doc CAPTCHA va thoi han roi xoa hai thuoc tinh
     * - Thieu han hoac da het han thi tra null; con han tra CAPTCHA
     */
    // author: HuyLQ
    public static String consumeCaptcha(HttpSession session) {
        synchronized (session) {
            String value = (String) session.getAttribute("captcha");
            Long expires = (Long) session.getAttribute("captchaExpires");
            session.removeAttribute("captcha");
            session.removeAttribute("captchaExpires");
            if (expires == null) {
                return null;
            }
            if (expires <= System.currentTimeMillis()) {
                return null;
            }
            return value;
        }
    }
}
