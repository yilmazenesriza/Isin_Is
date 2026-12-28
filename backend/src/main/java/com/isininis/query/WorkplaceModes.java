package com.isininis.query;

import com.isininis.text.TextKit;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class WorkplaceModes {
    public static final String ONSITE = "ONSITE";
    public static final String REMOTE = "REMOTE";
    public static final String HYBRID = "HYBRID";

    private WorkplaceModes() {
    }

    public static String normalize(List<String> requested) {
        if (requested == null) {
            return "";
        }
        if (requested.isEmpty()) {
            throw new IllegalArgumentException("En az bir çalışma düzeni seç.");
        }
        Set<String> selected = new LinkedHashSet<>();
        for (String raw : requested) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String mode = raw.trim().toUpperCase(Locale.ROOT);
            if (!ONSITE.equals(mode) && !REMOTE.equals(mode) && !HYBRID.equals(mode)) {
                throw new IllegalArgumentException("Çalışma düzeni seçimi geçersiz.");
            }
            selected.add(mode);
        }
        if (selected.isEmpty()) {
            throw new IllegalArgumentException("En az bir çalışma düzeni seç.");
        }
        if (selected.size() == 3) {
            return "";
        }
        List<String> ordered = new ArrayList<>();
        if (selected.contains(ONSITE)) {
            ordered.add(ONSITE);
        }
        if (selected.contains(REMOTE)) {
            ordered.add(REMOTE);
        }
        if (selected.contains(HYBRID)) {
            ordered.add(HYBRID);
        }
        return String.join(",", ordered);
    }

    public static boolean includes(String title, String city, String summary, String selected) {
        String modes = selected == null ? "" : selected.trim();
        if (modes.isEmpty()) {
            return true;
        }
        String classified = classify(title, city, summary);
        for (String mode : modes.split(",")) {
            if (classified.equals(mode.trim())) {
                return true;
            }
        }
        return false;
    }

    public static String classify(String title, String city, String summary) {
        String titleCity = TextKit.fold((title == null ? "" : title) + "\n" + (city == null ? "" : city));
        String summaryText = summary == null ? "" : summary;
        String summaryHead = TextKit.fold(summaryText.length() > 120 ? summaryText.substring(0, 120) : summaryText);
        String folded = TextKit.fold((title == null ? "" : title) + "\n"
                + (city == null ? "" : city) + "\n"
                + summaryText);
        boolean hybrid = containsAny(folded, "hibrit", "hybrid");
        boolean remote = containsAny(titleCity, "uzaktan", "remote", "home office", "homeoffice",
                "evden calis", "work from home", "wfh")
                || containsAny(summaryHead, "uzaktan", "remote", "home office", "homeoffice",
                "evden calis", "work from home", "wfh")
                || containsAny(folded, "uzaktan calis", "uzaktan is", "remote work", "remote job",
                "remote position", "remote full-time", "remote full time", "work from home",
                "home office", "homeoffice", "evden calis");
        boolean onsite = containsAny(folded, "is yerinde", "isyerinde", "ofisten", "on-site",
                "onsite", "yerinde calisma");
        if (hybrid || (remote && onsite)) {
            return HYBRID;
        }
        if (remote) {
            return REMOTE;
        }
        return ONSITE;
    }

    private static boolean containsAny(String folded, String... needles) {
        for (String needle : needles) {
            if (folded.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
