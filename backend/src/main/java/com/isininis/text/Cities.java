package com.isininis.text;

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
            if (city != null && TextKit.containsTerm(text, city)) {
                return city.trim();
            }
        }
        return null;
    }
}
