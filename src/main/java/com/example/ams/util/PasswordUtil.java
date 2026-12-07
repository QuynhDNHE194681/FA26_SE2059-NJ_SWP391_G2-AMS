/**
 * Bam va kiem tra mat khau tai khoan
 * <p>
 * Tong quan: hash tao gia tri BCrypt; matches doi chieu mat khau voi gia tri
 * BCrypt; ho tro mat khau nguyen van cu de Service nang cap sau khi xac thuc dung
 */
package com.example.ams.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    // Ngan khoi tao lop tien ich mat khau

    private PasswordUtil() {}

    /**
     * Bam mat khau bang BCrypt
     *
     * Cac phan xu ly trong ham
     * - Tu choi mat khau thieu/rong hoac vuot 72 byte UTF-8
     * - Tao salt voi cost 12, bam va tra hash
     */
    public static String hash(String raw) {
        if (raw == null || raw.isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }
        // BCrypt chi xu ly toi da 72 byte; chan thay vi am tham bo phan du cua mat khau
        byte[] passwordBytes = raw.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        if (passwordBytes.length > 72) {
            throw new IllegalArgumentException("Password must be at most 72 UTF-8 bytes.");
        }
        String salt = BCrypt.gensalt(12);
        String passwordHash = BCrypt.hashpw(raw, salt);
        return passwordHash;
    }

    /**
     * Doi chieu mat khau nhap vao voi mat khau luu
     *
     * Cac phan xu ly trong ham
     * - Thieu dau vao thi tra false
     * - Neu BCrypt: kiem tra gioi han byte, dung checkpw() va xu ly hash loi
     * - Neu nguyen van cu: so sanh de Service co the nang cap sau xac thuc
     */
    // author: HuyLQ
    public static boolean matches(String raw, String stored) {
        if (raw == null || stored == null) {
            return false;
        }
        if (isBcryptHash(stored)) {
            byte[] passwordBytes = raw.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            if (passwordBytes.length > 72) {
                return false;
            }
            try {
                return BCrypt.checkpw(raw, stored);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return raw.equals(stored);
    }

    /**
     * Nhan dien chuoi luu co dang BCrypt
     *
     * Cac phan xu ly trong ham
     * - Kiem tra khong null, dai 60 ky tu va bat dau bang $2
     */
    // author: HuyLQ
    public static boolean isBcryptHash(String stored) {
        if (stored == null) {
            return false;
        }
        if (stored.length() != 60) {
            return false;
        }
        return stored.startsWith("$2");
    }
}
