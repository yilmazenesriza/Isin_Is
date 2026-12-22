package com.isininis.text;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class TextKit {
    private static final Locale TR = Locale.forLanguageTag("tr");

    private TextKit() {}

    public static String fold(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String lower = value.toLowerCase(TR);
        StringBuilder out = new StringBuilder(lower.length());
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            out.append(switch (c) {
                case 'ı', 'i' -> 'i';
                case 'ş' -> 's';
                case 'ğ' -> 'g';
                case 'ü' -> 'u';
                case 'ö' -> 'o';
                case 'ç' -> 'c';
                default -> c;
            });
        }
        return out.toString();
    }

    public static boolean containsTerm(String haystack, String term) {
        String hay = fold(haystack);
        String needle = fold(term).trim();
        if (needle.length() < 2 || hay.isEmpty()) {
            return false;
        }
        int from = 0;
        while (from < hay.length()) {
            int index = hay.indexOf(needle, from);
            if (index < 0) {
                return false;
            }
            boolean leftOk = index == 0 || !Character.isLetterOrDigit(hay.charAt(index - 1));
            int end = index + needle.length();
            boolean rightOk = end >= hay.length() || !Character.isLetterOrDigit(hay.charAt(end));
            if (leftOk && rightOk) {
                return true;
            }
            from = index + 1;
        }
        return false;
    }

    public static boolean tokenStartsWith(String haystack, String stem) {
        String needle = fold(stem).trim();
        if (needle.length() < 5) {
            return false;
        }
        for (String token : fold(haystack).split("[^a-z0-9]+")) {
            if (token.startsWith(needle) && token.length() <= needle.length() + 6) {
                return true;
            }
        }
        return false;
    }

    public static String snippet(String raw, String term) {
        if (raw == null || term == null) {
            return "";
        }
        String folded = fold(raw);
        String needle = fold(term).trim();
        int index = folded.indexOf(needle);
        if (index < 0 || index >= raw.length()) {
            return "";
        }
        int start = Math.max(0, index - 42);
        int end = Math.min(raw.length(), Math.min(folded.length(), index + needle.length() + 48));
        String cut = raw.substring(start, end).replaceAll("\\s+", " ").trim();
        if (start > 0) {
            cut = "…" + cut;
        }
        if (end < raw.length()) {
            cut = cut + "…";
        }
        return cut;
    }

    public static List<String> cleanList(List<String> values, int maxItems) {
        if (values == null) {
            return List.of();
        }
        Set<String> unique = new LinkedHashSet<>();
        for (String value : values) {
            if (value == null) {
                continue;
            }
            String trimmed = value.trim().replaceAll("\\s+", " ");
            if (trimmed.length() < 2 || trimmed.length() > 48) {
                continue;
            }
            unique.add(trimmed);
            if (unique.size() >= maxItems) {
                break;
            }
        }
        return new ArrayList<>(unique);
    }

    /** PostgreSQL UTF8 metninde 0x00 kabul etmez; PDF ve sayfa metninden gelen boş baytları atar. */
    public static String stored(String value) {
        if (value == null || value.isEmpty()) {
            return value == null ? "" : value;
        }
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == 0 || (c < 32 && c != '\n' && c != '\r' && c != '\t')) {
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }

    public static String clip(String value, int max) {
        if (value == null) {
            return "";
        }
        String compact = stored(value).replaceAll("\\s+", " ").trim();
        if (compact.length() <= max) {
            return compact;
        }
        return compact.substring(0, max).trim();
    }

    public static int age(java.time.LocalDate birthDate, java.time.LocalDate today) {
        if (birthDate == null) {
            return -1;
        }
        return java.time.Period.between(birthDate, today).getYears();
    }
}
