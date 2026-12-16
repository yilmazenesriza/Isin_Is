package com.isininis.text;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TurkishDates {
    public static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final List<String> MONTHS = List.of(
            "ocak", "subat", "mart", "nisan", "mayis", "haziran",
            "temmuz", "agustos", "eylul", "ekim", "kasim", "aralik"
    );
    private static final Pattern RANGE = Pattern.compile("(\\d{1,2})\\s+([a-z]+)\\s*-\\s*(\\d{1,2})\\s+([a-z]+)");
    private static final Pattern SINGLE = Pattern.compile("(\\d{1,2})\\s+([a-z]+)");

    private TurkishDates() {}

    public record Range(LocalDate start, LocalDate end) {}

    public static Range parseRange(String raw) {
        String folded = TextKit.fold(raw);
        Matcher matcher = RANGE.matcher(folded);
        if (matcher.find()) {
            LocalDate start = date(intOrZero(matcher.group(1)), month(matcher.group(2)));
            LocalDate end = date(intOrZero(matcher.group(3)), month(matcher.group(4)));
            if (start != null && end != null && end.isBefore(start)) {
                end = end.plusYears(1);
            }
            return new Range(start, end);
        }
        Matcher one = SINGLE.matcher(folded);
        if (one.find()) {
            LocalDate day = date(intOrZero(one.group(1)), month(one.group(2)));
            return new Range(day, null);
        }
        return new Range(null, null);
    }

    private static int month(String name) {
        int index = MONTHS.indexOf(name);
        return index < 0 ? 0 : index + 1;
    }

    private static int intOrZero(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static LocalDate date(int day, int month) {
        if (month < 1 || month > 12 || day < 1 || day > 31) {
            return null;
        }
        int year = LocalDate.now(ISTANBUL).getYear();
        try {
            return LocalDate.of(year, month, day);
        } catch (RuntimeException ex) {
            return null;
        }
    }
}
