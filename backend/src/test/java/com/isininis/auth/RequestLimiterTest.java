package com.isininis.auth;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestLimiterTest {
    @Test
    void blocksAfterLimit() {
        RequestLimiter limiter = new RequestLimiter();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.10");
        request.addHeader("X-Forwarded-For", "198.51.100.9");
        request.addHeader("X-Real-IP", "203.0.113.10");
        assertDoesNotThrow(() -> limiter.check("login", request, "a@example.com", 2, Duration.ofMinutes(15)));
        assertDoesNotThrow(() -> limiter.check("login", request, "a@example.com", 2, Duration.ofMinutes(15)));
        assertThrows(TooManyRequestsException.class,
                () -> limiter.check("login", request, "a@example.com", 2, Duration.ofMinutes(15)));
    }

    @Test
    void ignoresForwardedForWhenChoosingClient() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.10");
        request.addHeader("X-Forwarded-For", "198.51.100.9");
        org.junit.jupiter.api.Assertions.assertEquals("203.0.113.10", RequestLimiter.clientIp(request));
        request.addHeader("X-Real-IP", "192.0.2.8");
        org.junit.jupiter.api.Assertions.assertEquals("192.0.2.8", RequestLimiter.clientIp(request));
    }
}
