package com.isininis.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

@Service
public class BotChallengeService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final JdbcTemplate jdbc;

    public BotChallengeService(JdbcTemplate jdbc, RateLimitSchema schema) {
        this.jdbc = jdbc;
    }

    public Map<String, String> issue() {
        int left = 2 + RANDOM.nextInt(8);
        int right = 2 + RANDOM.nextInt(8);
        String id = UUID.randomUUID().toString();
        Instant now = Instant.now();
        jdbc.update("delete from bot_challenges where expires_at < ?", Timestamp.from(now));
        jdbc.update("""
                insert into bot_challenges (id, answer_hash, issued_at, expires_at)
                values (?, ?, ?, ?)
                """, id, sha256(Integer.toString(left + right)), Timestamp.from(now), Timestamp.from(now.plusSeconds(300)));
        return Map.of("id", id, "question", left + " + " + right);
    }

    public void verify(String id, String answer, String honeypot) {
        if (honeypot != null && !honeypot.isBlank()) {
            throw new IllegalArgumentException("İstek doğrulanamadı. Sayfayı yenileyip yeniden dene.");
        }
        if (id == null || id.isBlank() || answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Doğrulama sorusunu yanıtla.");
        }
        Instant now = Instant.now();
        var rows = jdbc.query("""
                select answer_hash, issued_at, expires_at from bot_challenges where id = ?
                """, (rs, row) -> new Challenge(
                rs.getString("answer_hash"),
                rs.getTimestamp("issued_at").toInstant(),
                rs.getTimestamp("expires_at").toInstant()
        ), id.trim());
        jdbc.update("delete from bot_challenges where id = ?", id.trim());
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Doğrulama sorusu geçersiz. Yenisini al.");
        }
        Challenge challenge = rows.get(0);
        if (challenge.expiresAt.isBefore(now) || challenge.issuedAt.plusSeconds(1).isAfter(now)) {
            throw new IllegalArgumentException("Doğrulama sorusu geçersiz. Yenisini al.");
        }
        if (!challenge.answerHash.equals(sha256(answer.trim()))) {
            throw new IllegalArgumentException("Doğrulama sorusu hatalı.");
        }
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private record Challenge(String answerHash, Instant issuedAt, Instant expiresAt) {}
}
