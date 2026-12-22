package com.isininis.source;

import com.isininis.domain.Profile;
import com.isininis.text.TextKit;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class SearchTerms {
    private static final Set<String> NOISY = Set.of(
            "html", "css", "git", "github", "gitlab", "maven", "gradle", "bootstrap",
            "cursor", "claude", "sql", "junit", "junit5"
    );
    private static final Set<String> SUMMARY_STOP = Set.of(
            "olarak", "yaptim", "gorev", "yillik", "firma", "firmasi", "firmasin", "firmasinda",
            "calistim", "calisiyorum", "deneyim", "deneyimi", "ozet", "icin", "gibi", "daha",
            "olan", "oldu", "sonra", "once", "veya", "ile", "bir", "bu", "da", "de",
            "yil", "sene", "ay", "ve", "the", "and", "for", "with", "from",
            "uzerinde", "gorevde",
            "saglik", "bilgi", "sistem", "sistemi", "sistemleri", "teknoloji", "teknolojileri",
            "hizmet", "hizmetleri", "medikal", "yazilim", "bilisim", "sirket", "sirketi"
    );

    private SearchTerms() {}

    public static List<String> from(Profile profile, int limit) {
        Set<String> terms = new LinkedHashSet<>();
        addDistinctive(terms, profile.getOccupations(), 8);
        addDistinctive(terms, profile.skillSignals(), 12);
        addDistinctive(terms, profile.getKeywords(), 10);
        addDistinctive(terms, experience(profile), 6);
        addDepartment(terms, profile);
        addRoleWords(terms, profile);
        return clip(terms, limit);
    }

    /** LinkedIn başlıkları çoğu zaman meslek unvanı yerine Java, Full Stack gibi kelimeler kullanır. */
    public static List<String> linkedIn(Profile profile, int limit) {
        Set<String> terms = new LinkedHashSet<>();
        addDistinctive(terms, profile.getKeywords(), 6);
        addDistinctive(terms, profile.skillSignals(), 8);
        addDistinctive(terms, experience(profile), 4);
        addDistinctive(terms, profile.getOccupations(), 4);
        addDepartment(terms, profile);
        addRoleWords(terms, profile);
        return clip(terms, limit);
    }

    /** İŞKUR Meslek alanı: meslek, yetenek, anahtar kelime ve deneyim özeti. */
    public static List<String> occupations(Profile profile, int limit) {
        Set<String> terms = new LinkedHashSet<>();
        addDistinctive(terms, profile.getOccupations(), 6);
        addDistinctive(terms, profile.skillSignals(), 6);
        addDistinctive(terms, profile.getKeywords(), 6);
        addDistinctive(terms, experience(profile), 4);
        addDepartment(terms, profile);
        addRoleWords(terms, profile);
        return clip(terms, limit);
    }

    public static List<String> experience(Profile profile) {
        String summary = profile == null ? null : profile.getExperienceSummary();
        if (summary == null || summary.isBlank()) {
            return List.of();
        }
        Set<String> terms = new LinkedHashSet<>();
        addMentioned(terms, summary, profile.skillSignals());
        addMentioned(terms, summary, profile.getKeywords());
        addMentioned(terms, summary, profile.getOccupations());
        addMentioned(terms, summary, profile.getProgrammingLanguages());
        int extra = 0;
        for (String token : summary.split("[^\\p{L}\\p{N}+#]+")) {
            if (extra >= 3) {
                break;
            }
            String trimmed = token.trim();
            String folded = TextKit.fold(trimmed);
            if (folded.length() < 5 || NOISY.contains(folded) || SUMMARY_STOP.contains(folded)) {
                continue;
            }
            if (containsFolded(terms, folded)) {
                continue;
            }
            terms.add(trimmed);
            extra++;
        }
        return new ArrayList<>(terms);
    }

    private static void addDepartment(Set<String> terms, Profile profile) {
        if (profile.getDepartment() == null || profile.getDepartment().isBlank()) {
            return;
        }
        String department = profile.getDepartment().trim();
        if (TextKit.fold(department).length() >= 4) {
            terms.add(department);
        }
    }

    private static void addMentioned(Set<String> terms, String summary, List<String> values) {
        if (values == null) {
            return;
        }
        for (String value : values) {
            if (value == null || value.isBlank()) {
                continue;
            }
            if (TextKit.containsTerm(summary, value.trim())) {
                terms.add(value.trim());
            }
        }
    }

    private static List<String> clip(Set<String> terms, int limit) {
        List<String> list = new ArrayList<>();
        for (String term : terms) {
            if (list.size() >= limit) {
                break;
            }
            list.add(term);
        }
        return list;
    }

    private static void addDistinctive(Set<String> terms, List<String> values, int cap) {
        if (values == null) {
            return;
        }
        int added = 0;
        for (String value : values) {
            if (value == null) {
                continue;
            }
            String trimmed = value.trim();
            String folded = TextKit.fold(trimmed);
            if (folded.length() < 3 || NOISY.contains(folded) || terms.contains(trimmed)) {
                continue;
            }
            if (folded.equals("spring") && containsFolded(terms, "spring boot")) {
                continue;
            }
            terms.add(trimmed);
            added++;
            if (added >= cap) {
                return;
            }
        }
    }

    private static void addRoleWords(Set<String> terms, Profile profile) {
        boolean writesCode = containsFolded(terms, "spring") || containsFolded(terms, "react")
                || containsFolded(terms, "java") || containsFolded(terms, "python");
        String department = profile.getDepartment() == null ? "" : TextKit.fold(profile.getDepartment());
        if (writesCode || department.contains("bilgisayar") || department.contains("yazilim") || department.contains("bilisim")) {
            terms.add("yazılım");
            terms.add("bilgi işlem");
        }
        if (containsFolded(terms, "hbys")) {
            terms.add("HBYS");
        }
        if (department.contains("elektrik") || department.contains("elektronik")) {
            terms.add("elektronik");
        }
        if (department.contains("ogretmen")) {
            terms.add("öğretmen");
        }
        if (department.contains("hemsire")) {
            terms.add("hemşire");
        }
        if (department.contains("muhasebe")) {
            terms.add("muhasebe");
        }
        if (profile.getKeywords() == null) {
            return;
        }
        addDistinctive(terms, profile.getKeywords(), 8);
        for (String keyword : profile.getKeywords()) {
            String folded = TextKit.fold(keyword);
            if (folded.contains("full") && folded.contains("stack")) {
                terms.add("full stack");
            }
        }
    }

    private static boolean containsFolded(Set<String> terms, String needle) {
        String foldedNeedle = TextKit.fold(needle);
        for (String term : terms) {
            if (TextKit.fold(term).contains(foldedNeedle)) {
                return true;
            }
        }
        return false;
    }
}
