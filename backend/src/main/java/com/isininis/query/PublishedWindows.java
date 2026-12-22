package com.isininis.query;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public final class PublishedWindows {
    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");

    private PublishedWindows() {
    }

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        return switch (raw.trim()) {
            case "1d", "7d", "30d", "90d", "180d", "365d" -> raw.trim();
            default -> throw new IllegalArgumentException("Yayın tarihi seçimi geçersiz.");
        };
    }

    public static boolean includes(LocalDate publishedAt, String window) {
        return includes(publishedAt, window, Instant.now());
    }

    static boolean includes(LocalDate publishedAt, String window, Instant now) {
        String selected = window == null ? "" : window.trim();
        if (selected.isEmpty()) {
            return true;
        }
        if (publishedAt == null) {
            return false;
        }
        int maxDays = switch (selected) {
            case "1d" -> 1;
            case "7d" -> 7;
            case "30d" -> 30;
            case "90d" -> 90;
            case "180d" -> 180;
            case "365d" -> 365;
            default -> throw new IllegalArgumentException("Yayın tarihi seçimi geçersiz.");
        };
        Instant published = publishedAt.atStartOfDay(ISTANBUL).toInstant();
        double ageDays = (now.toEpochMilli() - published.toEpochMilli()) / 86_400_000d;
        return ageDays <= maxDays + 1;
    }
}
