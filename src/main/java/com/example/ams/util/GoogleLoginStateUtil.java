package com.example.ams.util;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

// Giu ma state trong session de nhan biet callback thuoc dung luot ket noi Google
public final class GoogleLoginStateUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long VALIDITY_MILLIS = 5 * 60_000L;

    private GoogleLoginStateUtil() {}

    /**
     * Chuan bi ma state cho mot luot Google Login
     *
     * Cac phan xu ly trong ham
     * - Sinh 32 byte ngau nhien va ma hoa Base64 URL
     * - Khoa session roi luu state va thoi han nam phut, thay ma cu
     */
    // author: HuyLQ
    public static String prepare(HttpSession session) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        synchronized (session) {
            session.setAttribute("googleLoginState", state);
            session.setAttribute("googleLoginStateExpires", System.currentTimeMillis() + VALIDITY_MILLIS);
            session.setAttribute("googleLoginNonce", randomValue());
            session.setAttribute("googleLoginVerifier", randomValue());
        }
        return state;
    }

    /**
     * Kiem tra va tieu thu state cua callback Google
     *
     * Cac phan xu ly trong ham
     * - Khong co session thi tra false
     * - Khoa session, doc state/han roi xoa ngay de chi dung mot lan
     * - Thieu du lieu hoac het han tra false; con han so sanh hai mang byte
     */
    // author: HuyLQ
    public static boolean consume(HttpSession session, String suppliedState) {
        return consumeContext(session, suppliedState) != null;
    }

    // Nonce/verifier o server; khong dua code verifier hoac token vao trang HTML
    // author: HuyLQ
    public record PendingLogin(String nonce, String verifier) {}

    /**
     * Nhan thong tin luot Google Login va xoa sau khi su dung
     * Cac phan xu ly trong ham
     * - Doc state, nonce, verifier va thoi han tu session
     * - Xoa toan bo luot dang nhap truoc khi doi chieu de khong phat lai callback
     * - Chi tra du lieu khi state khop va chua het han
     */
    // author: HuyLQ
    public static PendingLogin consumeContext(HttpSession session, String suppliedState) {
        if (session == null) {
            return null;
        }
        synchronized (session) {
            String expected = (String) session.getAttribute("googleLoginState");
            Long expires = (Long) session.getAttribute("googleLoginStateExpires");
            String nonce = (String) session.getAttribute("googleLoginNonce");
            String verifier = (String) session.getAttribute("googleLoginVerifier");
            session.removeAttribute("googleLoginState");
            session.removeAttribute("googleLoginStateExpires");
            session.removeAttribute("googleLoginNonce");
            session.removeAttribute("googleLoginVerifier");
            if (expected == null || suppliedState == null || expires == null || nonce == null || verifier == null) {
                return null;
            }
            if (expires <= System.currentTimeMillis()) {
                return null;
            }
            byte[] expectedBytes = expected.getBytes(StandardCharsets.UTF_8);
            byte[] suppliedBytes = suppliedState.getBytes(StandardCharsets.UTF_8);
            if (!MessageDigest.isEqual(expectedBytes, suppliedBytes)) {
                return null;
            }
            return new PendingLogin(nonce, verifier);
        }
    }

    // author: HuyLQ
    private static String randomValue() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
