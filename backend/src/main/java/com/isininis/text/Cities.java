package com.isininis.text;

import java.util.ArrayList;
import java.util.List;

public final class Cities {
    public static final List<String> ALL = List.of(
            "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Amasya", "Ankara", "Antalya", "Artvin",
            "Aydın", "Balıkesir", "Bilecik", "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa",
            "Çanakkale", "Çankırı", "Çorum", "Denizli", "Diyarbakır", "Edirne", "Elazığ", "Erzincan",
            "Erzurum", "Eskişehir", "Gaziantep", "Giresun", "Gümüşhane", "Hakkari", "Hatay", "Isparta",
            "Mersin", "İstanbul", "İzmir", "Kars", "Kastamonu", "Kayseri", "Kırklareli", "Kırşehir",
            "Kocaeli", "Konya", "Kütahya", "Malatya", "Manisa", "Kahramanmaraş", "Mardin", "Muğla",
            "Muş", "Nevşehir", "Niğde", "Ordu", "Rize", "Sakarya", "Samsun", "Siirt", "Sinop",
            "Sivas", "Tekirdağ", "Tokat", "Trabzon", "Tunceli", "Şanlıurfa", "Uşak", "Van",
            "Yozgat", "Zonguldak", "Aksaray", "Bayburt", "Karaman", "Kırıkkale", "Batman", "Şırnak",
            "Bartın", "Ardahan", "Iğdır", "Yalova", "Karabük", "Kilis", "Osmaniye", "Düzce"
    );

    private Cities() {}

    /**
     * Kaynaklardaki şehir yazımlarını tekilleştirir.
     * İstanbul(Avr.) / İstanbul(Asya) korunur; Greater Istanbul, "İstanbul, Türkiye" vb. → İstanbul.
     */
    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim().replaceAll("\\s+", " ");
        String folded = TextKit.fold(trimmed);
        if (folded.contains("istanbul")) {
            if (folded.contains("asya") || folded.contains("anadolu") || folded.contains("asian")) {
                return "İstanbul(Asya)";
            }
            if (folded.contains("avr") || folded.contains("avrupa") || folded.contains("europe")
                    || folded.contains("european")) {
                return "İstanbul(Avr.)";
            }
            return "İstanbul";
        }
        String withoutCountry = trimmed.replaceAll("(?i)\\s*,\\s*(Türkiye|Turkey|TR)\\s*$", "").trim();
        if (withoutCountry.isBlank()) {
            return null;
        }
        String foldedPlain = TextKit.fold(withoutCountry);
        for (String city : ALL) {
            if (foldedPlain.equals(TextKit.fold(city))) {
                return city;
            }
        }
        for (String city : ALL) {
            if (TextKit.containsTerm(withoutCountry, city)) {
                return city;
            }
        }
        return withoutCountry;
    }

    public static boolean looksTurkish(String location) {
        if (location == null || location.isBlank()) {
            return true;
        }
        String folded = TextKit.fold(location);
        if (folded.contains("turkiye") || folded.contains("turkey") || folded.contains("remote")
                || folded.contains("hybrid") || folded.contains("uzaktan")) {
            return true;
        }
        for (String city : ALL) {
            if (TextKit.containsTerm(location, city)) {
                return true;
            }
        }
        return false;
    }

    public static String findMentioned(String text, List<String> preferred) {
        if (preferred == null) {
            return null;
        }
        for (String city : preferred) {
            if (city != null && mentions(text, city)) {
                return city.trim();
            }
        }
        return null;
    }

    public static boolean allowed(List<String> preferredCities, String city, String text) {
        List<String> preferred = clean(preferredCities);
        if (preferred.isEmpty()) {
            return true;
        }
        String normalized = normalize(city);
        if (normalized != null && !normalized.isBlank() && !nationwide(normalized)) {
            return preferred.stream().anyMatch(item -> samePlace(item, normalized));
        }
        String hay = text == null ? "" : text;
        if (findMentioned(hay, preferred) != null) {
            return true;
        }
        return findMentioned(hay, ALL) == null;
    }

    public static boolean samePlace(String left, String right) {
        String a = root(left);
        String b = root(right);
        return a != null && a.equals(b);
    }

    private static boolean nationwide(String city) {
        String folded = TextKit.fold(city).replace("*", " ").replaceAll("\\s+", " ").trim();
        return folded.equals("turkiye")
                || folded.equals("turkey")
                || folded.contains("tum turkiye")
                || folded.contains("cesitli")
                || folded.contains("remote")
                || folded.contains("uzaktan")
                || folded.contains("hybrid");
    }

    private static boolean mentions(String text, String city) {
        if (text == null || city == null || city.isBlank()) {
            return false;
        }
        if (TextKit.containsTerm(text, city)) {
            return true;
        }
        return TextKit.fold(city).contains("istanbul") && TextKit.fold(text).contains("istanbul");
    }

    private static String root(String city) {
        String normalized = normalize(city);
        if (normalized == null) {
            return null;
        }
        if (TextKit.fold(normalized).contains("istanbul")) {
            return "İstanbul";
        }
        return normalized;
    }

    private static List<String> clean(List<String> cities) {
        List<String> preferred = new ArrayList<>();
        if (cities == null) {
            return preferred;
        }
        for (String city : cities) {
            if (city != null && !city.isBlank()) {
                preferred.add(city.trim());
            }
        }
        return preferred;
    }
}
