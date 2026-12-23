package com.isininis.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RequestLimiter {
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final JdbcTemplate jdbc;

    public RequestLimiter() {
        this.jdbc = null;
    }

    @Autowired
    public RequestLimiter(JdbcTemplate jdbc, RateLimitSchema schema) {
        this.jdbc = jdbc;
    }

    public void check(String bucket, HttpServletRequest request, String extra, int max, Duration window) {
        String key = bucket + "|" + clientIp(request) + "|" + (extra == null ? "" : extra.trim().toLowerCase());
        int count = jdbc == null ? bumpMemory(key, window) : bumpStore(key, window);
        if (count > max) {
            throw new TooManyRequestsException("Çok fazla deneme. Biraz sonra yeniden dene.");
        }
    }

    private int bumpMemory(String key, Duration window) {
        Instant now = Instant.now();
        Window current = windows.compute(key, (ignored, existing) -> {
            if (existing == null || existing.resetAt.isBefore(now)) {
                return new Window(1, now.plus(window));
            }
            return new Window(existing.count + 1, existing.resetAt);
        });
        if (windows.size() > 20_000) {
            windows.entrySet().removeIf(entry -> entry.getValue().resetAt.isBefore(now));
        }
        return current.count;
    }

    private int bumpStore(String key, Duration window) {
        Instant now = Instant.now();
        Instant resetAt = now.plus(window);
        Integer count = jdbc.queryForObject("""
                insert into rate_limit_windows (limit_key, hit_count, reset_at)
                values (?, 1, ?)
                on conflict (limit_key) do update set
                  hit_count = case when rate_limit_windows.reset_at < ? then 1 else rate_limit_windows.hit_count + 1 end,
                  reset_at = case when rate_limit_windows.reset_at < ? then excluded.reset_at else rate_limit_windows.reset_at end
                returning hit_count
                """, Integer.class, key, Timestamp.from(resetAt), Timestamp.from(now), Timestamp.from(now));
        jdbc.update("delete from rate_limit_windows where reset_at < ?", Timestamp.from(now.minus(Duration.ofHours(2))));
        return count == null ? 1 : count;
    }

    static String clientIp(HttpServletRequest request) {
        String realIp = request.getHeader("X-Real-IP");
        if (usableIp(realIp)) {
            return realIp.trim();
        }
        return request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
    }

    private static boolean usableIp(String value) {
        if (value == null) {
            return false;
        }
        String clean = value.trim();
        return !clean.isEmpty() && clean.length() <= 64 && !clean.contains(",") && !clean.contains(" ");
    }

    private record Window(int count, Instant resetAt) {}
}
