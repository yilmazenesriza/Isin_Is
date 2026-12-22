package com.isininis.query;

import java.time.LocalDate;
import java.time.ZoneId;

public final class Deadlines {
    static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    private Deadlines() {
    }

    public static boolean stillOpen(LocalDate deadline) {
        return stillOpen(deadline, LocalDate.now(ZONE));
    }

    static boolean stillOpen(LocalDate deadline, LocalDate today) {
        return deadline == null || !deadline.isBefore(today);
    }

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }
}
