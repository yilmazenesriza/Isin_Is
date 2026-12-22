package com.isininis.query;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PublishedWindowsTest {
    private static final Instant NOW = Instant.parse("2026-12-22T12:00:00Z");

    @Test
    void allWindowKeepsUndatedListings() {
        assertTrue(PublishedWindows.includes(null, "", NOW));
        assertTrue(PublishedWindows.includes(LocalDate.of(2020, 1, 1), null, NOW));
    }

    @Test
    void selectedWindowUsesTheSameDaySlackAsTheMatchList() {
        assertTrue(PublishedWindows.includes(LocalDate.of(2026, 12, 22), "1d", NOW));
        assertTrue(PublishedWindows.includes(LocalDate.of(2026, 12, 21), "1d", NOW));
        assertFalse(PublishedWindows.includes(LocalDate.of(2026, 12, 19), "1d", NOW));
        assertFalse(PublishedWindows.includes(null, "7d", NOW));
        assertTrue(PublishedWindows.includes(LocalDate.of(2026, 12, 16), "7d", NOW));
    }

    @Test
    void rejectsUnknownWindow() {
        assertThrows(IllegalArgumentException.class, () -> PublishedWindows.normalize("2d"));
    }
}
