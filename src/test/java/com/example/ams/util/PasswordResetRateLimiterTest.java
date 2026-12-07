package com.example.ams.util;

import static org.junit.Assert.*;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;

public class PasswordResetRateLimiterTest {

    @Test
    public void limitsGuessesPerAddressAndResetsAfterTenMinutes() {
        AtomicLong time = new AtomicLong(1_000L);
        PasswordResetRateLimiter limiter = new PasswordResetRateLimiter(time::get);
        for (int i = 0; i < 10; i++) assertTrue(limiter.allowCodeAttempt("192.0.2.1"));
        assertFalse(limiter.allowCodeAttempt("192.0.2.1"));
        assertTrue(limiter.allowCodeAttempt("192.0.2.2"));
        assertTrue(limiter.allowRequest("192.0.2.1"));

        time.addAndGet(600_000L);
        assertTrue(limiter.allowCodeAttempt("192.0.2.1"));
    }

    @Test
    public void limitsEmailRequestsPerAddress() {
        PasswordResetRateLimiter limiter = new PasswordResetRateLimiter();
        for (int i = 0; i < 10; i++) assertTrue(limiter.allowRequest("192.0.2.3"));
        assertFalse(limiter.allowRequest("192.0.2.3"));
    }
}
