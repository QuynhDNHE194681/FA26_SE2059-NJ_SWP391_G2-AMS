/**
 * Kiem tra du lieu dau vao cua bieu mau dang ky sinh vien
 * <p>
 * Tong quan: fullName kiem tra ho ten; username kiem tra ten dang nhap
 * gmail kiem tra dia chi Gmail; password kiem tra quy tac va do dai mat khau
 */
package com.example.ams.util;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

// Tap hop quy tac kiem tra du lieu dang ky sinh vien
public final class RegisterValidationUtil {

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9]{3,50}");
    private static final Pattern GMAIL = Pattern.compile(
        "[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@gmail\\.com",
        Pattern.CASE_INSENSITIVE
    );
    private static final Pattern PASSWORD = Pattern.compile("(?s)(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{8,32}");

    // Ngan khoi tao lop tien ich

    private RegisterValidationUtil() {}

    /**
     * Kiem tra ho ten
     *
     * Cac phan xu ly trong ham
     * - Kiem tra khong thieu, khong rong sau strip va toi da 100 ky tu
     */
    // author: HuyLQ
    public static boolean fullName(String value) {
        if (value == null) {
            return false;
        }
        String name = value.strip();
        if (name.isEmpty()) {
            return false;
        }
        if (name.length() > 100) {
            return false;
        }
        return true;
    }

    /**
     * Kiem tra ten dang nhap
     *
     * Cac phan xu ly trong ham
     * - Kiem tra khong null va dung mau 3–50 chu cai tieng Anh hoac chu so
     */
    // author: HuyLQ
    public static boolean username(String value) {
        if (value == null) {
            return false;
        }
        boolean matches = USERNAME.matcher(value).matches();
        return matches;
    }

    /**
     * Kiem tra dia chi Gmail
     *
     * Cac phan xu ly trong ham
     * - Kiem tra khong null, khong qua 100 ky tu va dung mau Gmail
     */
    // author: HuyLQ
    public static boolean gmail(String value) {
        if (value == null) {
            return false;
        }
        if (value.length() < 5 || value.length() > 100) {
            return false;
        }
        boolean matches = GMAIL.matcher(value).matches();
        return matches;
    }

    /**
     * Kiem tra quy tac tao mat khau
     *
     * Cac phan xu ly trong ham
     * - Kiem tra do dai, chu hoa, chu thuong, chu so va gioi han 72 byte UTF-8
     */
    // author: HuyLQ
    public static boolean password(String value) {
        if (value == null) {
            return false;
        }
        boolean matches = PASSWORD.matcher(value).matches();
        if (!matches) {
            return false;
        }
        byte[] passwordBytes = value.getBytes(StandardCharsets.UTF_8);
        if (passwordBytes.length > 72) {
            return false;
        }
        return true;
    }
}
