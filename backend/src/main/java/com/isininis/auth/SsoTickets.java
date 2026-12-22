package com.isininis.auth;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

public final class SsoTickets {
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private SsoTickets() {
    }

    public static String issue(String secret, String email, String name, Instant expiresAt) {
        String payload = String.join("\n",
                "v1",
                sanitize(email),
                sanitize(name),
                Long.toString(expiresAt.getEpochSecond()),
                UUID.randomUUID().toString());
        return encode(payload) + "." + encode(hmac(secret, payload));
    }

    public static Payload parse(String secret, String ticket) {
        if (ticket == null || !ticket.contains(".")) {
            throw new IllegalArgumentException("Giriş bileti geçersiz.");
        }
        String[] parts = ticket.split("\\.", 2);
        String payload = decodeToString(parts[0]);
        byte[] expected = hmac(secret, payload);
        byte[] actual = decode(parts[1]);
        if (!MessageDigest.isEqual(expected, actual)) {
            throw new IllegalArgumentException("Giriş bileti geçersiz.");
        }
        String[] lines = payload.split("\n", -1);
        if (lines.length != 5 || !"v1".equals(lines[0])) {
            throw new IllegalArgumentException("Giriş bileti geçersiz.");
        }
        Instant expiresAt = Instant.ofEpochSecond(Long.parseLong(lines[3]));
        if (expiresAt.isBefore(Instant.now())) {
            throw new IllegalArgumentException("Giriş biletinin süresi doldu.");
        }
        return new Payload(lines[1], lines[2], expiresAt, lines[4]);
    }

    private static String sanitize(String value) {
        return value == null ? "" : value.replace('\n', ' ').trim();
    }

    private static byte[] hmac(String secret, String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("Giriş bileti imzalanamadı.", ex);
        }
    }

    private static String encode(String value) {
        return encode(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String encode(byte[] value) {
        return ENCODER.encodeToString(value);
    }

    private static byte[] decode(String value) {
        try {
            return DECODER.decode(value);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Giriş bileti geçersiz.");
        }
    }

    private static String decodeToString(String value) {
        return new String(decode(value), StandardCharsets.UTF_8);
    }

    public record Payload(String email, String name, Instant expiresAt, String id) {
    }
}
