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
        assertDoesNotThrow(() -> limiter.check("login", request, "a@example.com", 2, Duration.ofMinutes(15)));
        assertDoesNotThrow(() -> limiter.check("login", request, "a@example.com", 2, Duration.ofMinutes(15)));
        assertThrows(TooManyRequestsException.class,
                () -> limiter.check("login", request, "a@example.com", 2, Duration.ofMinutes(15)));
    }
}
