package com.example.ams.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * Gioi han so yeu cau reset va so lan thu ma theo dia chi ket noi
 */
public final class PasswordResetRateLimiter {

    private static final long WINDOW_MILLIS = 10 * 60_000L;
    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final LongSupplier clock;

    // author: HuyLQ
    private record Window(int count, long expiresAt) {}

    public PasswordResetRateLimiter() {
        // Tach cach doc thoi gian de co the dung dong ho gia trong kiem thu
        this(
            new LongSupplier() {
                @Override
                // author: HuyLQ
                public long getAsLong() {
                    return System.currentTimeMillis();
                }
            }
        );
    }

    PasswordResetRateLimiter(LongSupplier clock) {
        this.clock = clock;
    }

    /**
     * Kiem tra gioi han yeu cau gui ma theo dia chi
     *
     * Cac phan xu ly trong ham
     * - Goi allow() voi nhom request va toi da 10 lan trong cua so thoi gian
     */
    // author: HuyLQ
    public boolean allowRequest(String address) {
        return allow("request:", address, 10);
    }

    /**
     * Kiem tra gioi han thu ma theo dia chi
     *
     * Cac phan xu ly trong ham
     * - Goi allow() voi nhom code va toi da 10 lan trong cua so thoi gian
     */
    // author: HuyLQ
    public boolean allowCodeAttempt(String address) {
        return allow("code:", address, 10);
    }

    /**
     * Doc va cap nhat bo dem trong vung synchronized
     *
     * Cac phan xu ly trong ham
     * - Chuan hoa dia chi thieu va tao khoa theo loai yeu cau
     * - Don du lieu het han, chan khoa moi neu bo nho da cham nguong
     * - Chua co/het cua so thi tao moi; da du luot thi tu choi; con luot thi tang dem
     * - Don bo dem het han khi can va tra ket qua cho phep
     */
    // author: HuyLQ
    private synchronized boolean allow(String prefix, String address, int limit) {
        long now = clock.getAsLong();
        String remoteAddress = address;
        if (remoteAddress == null) {
            remoteAddress = "unknown";
        }
        String key = prefix + remoteAddress;
        if (windows.size() >= 10_000) {
            removeExpiredWindows(now);
            if (windows.size() >= 10_000 && !windows.containsKey(key)) {
                return false;
            }
        }
        Window previous = windows.get(key);
        boolean permitted;
        if (previous == null || previous.expiresAt() <= now) {
            // Chua co bo dem hoac da het 10 phut: bat dau mot khoang dem moi
            Window newWindow = new Window(1, now + WINDOW_MILLIS);
            windows.put(key, newWindow);
            permitted = true;
        } else if (previous.count() >= limit) {
            permitted = false;
        } else {
            int newCount = previous.count() + 1;
            Window newWindow = new Window(newCount, previous.expiresAt());
            windows.put(key, newWindow);
            permitted = true;
        }
        if (windows.size() > 1_000) {
            removeExpiredWindows(now);
        }
        return permitted;
    }

    /**
     * Don cac cua so dem da het han
     *
     * Cac phan xu ly trong ham
     * - Duyet tung khoa va xoa khi expiresAt khong lon hon thoi gian hien tai
     */
    // author: HuyLQ
    private void removeExpiredWindows(long now) {
        for (Map.Entry<String, Window> entry : windows.entrySet()) {
            if (entry.getValue().expiresAt() <= now) {
                windows.remove(entry.getKey(), entry.getValue());
            }
        }
    }
}
