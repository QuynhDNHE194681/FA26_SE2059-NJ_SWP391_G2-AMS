/**
 * Tao, kiem tra dinh dang va bam ma xac minh email
 * <p>
 * Tong quan: generate sinh ma sau chu so; valid kiem tra dinh dang
 * hash bam ma de luu vao co so du lieu
 */
package com.example.ams.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

// Tap hop thao tac xu ly ma xac minh email
public final class VerificationTokenUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    // Ngan khoi tao lop tien ich

    private VerificationTokenUtil() {}

    /**
     * Sinh ma xac minh sau chu so
     *
     * Cac phan xu ly trong ham
     * - Sinh so ngau nhien va dinh dang thanh chuoi du sau chu so
     */
    // author: HuyLQ
    public static String generate() {
        int number = RANDOM.nextInt(1_000_000);
        String code = String.format(java.util.Locale.ROOT, "%06d", number);
        return code;
    }

    /**
     * Kiem tra ma co dung sau chu so
     *
     * Cac phan xu ly trong ham
     * - Thieu ma thi tra false; co ma thi kiem tra dinh dang
     */
    // author: HuyLQ
    public static boolean valid(String token) {
        if (token == null) {
            return false;
        }
        boolean matches = token.matches("[0-9]{6}");
        return matches;
    }

    /**
     * Bam ma xac minh truoc khi luu database
     *
     * Cac phan xu ly trong ham
     * - Chuyen ma sang UTF-8, bam SHA-256
     * - Ma hoa ket qua va lay phan hash theo do dai luu tru hien tai
     */
    // author: HuyLQ
    public static String hash(String token) {
        try {
            // Luu 80 bit dau cua SHA-256 trong cot VARCHAR(20) hien co
            byte[] tokenBytes = token.getBytes(StandardCharsets.UTF_8);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(tokenBytes);
            String fullHash = HexFormat.of().formatHex(hashBytes);
            String storedHash = fullHash.substring(0, 20);
            return storedHash;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
