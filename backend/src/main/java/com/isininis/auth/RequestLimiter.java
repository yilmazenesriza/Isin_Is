package com.isininis.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RequestLimiter {
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public void check(String bucket, HttpServletRequest request, String extra, int max, Duration window) {
        String key = bucket + "|" + clientIp(request) + "|" + (extra == null ? "" : extra.trim().toLowerCase());
        Instant now = Instant.now();
        Window current = windows.compute(key, (ignored, existing) -> {
            if (existing == null || existing.resetAt.isBefore(now)) {
                return new Window(1, now.plus(window));
            }
            return new Window(existing.count + 1, existing.resetAt);
        });
        if (current.count > max) {
            throw new TooManyRequestsException("Çok fazla deneme. Biraz sonra yeniden dene.");
        }
        if (windows.size() > 20_000) {
            windows.entrySet().removeIf(entry -> entry.getValue().resetAt.isBefore(now));
        }
    }

    static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
    }

    private record Window(int count, Instant resetAt) {}
}
