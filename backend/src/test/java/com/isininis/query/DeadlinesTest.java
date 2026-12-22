package com.isininis.query;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeadlinesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);

    @Test
    void keepsOpenAndUndatedListings() {
        assertTrue(Deadlines.stillOpen(null, TODAY));
        assertTrue(Deadlines.stillOpen(TODAY, TODAY));
        assertTrue(Deadlines.stillOpen(TODAY.plusDays(1), TODAY));
    }

    @Test
    void hidesListingsPastTheDeadlineDay() {
        assertFalse(Deadlines.stillOpen(TODAY.minusDays(1), TODAY));
    }
}
