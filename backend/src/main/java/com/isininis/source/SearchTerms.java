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

    private SearchTerms() {}

    public static List<String> from(Profile profile, int limit) {
        Set<String> terms = new LinkedHashSet<>();
        addDistinctive(terms, profile.getOccupations(), 6);
        addDistinctive(terms, profile.getProgrammingLanguages(), 4);
        addDistinctive(terms, profile.getSkills(), 4);
        addRoleWords(terms, profile);
        List<String> list = new ArrayList<>();
        for (String term : terms) {
            if (list.size() >= limit) {
                break;
            }
            list.add(term);
        }
        return list;
    }

    /** İŞKUR Meslek alanı: önce kayıtlı meslekler, yoksa bölüm/rol kelimeleri. */
    public static List<String> occupations(Profile profile, int limit) {
        Set<String> terms = new LinkedHashSet<>();
        addDistinctive(terms, profile.getOccupations(), limit);
        if (terms.isEmpty() && profile.getDepartment() != null && !profile.getDepartment().isBlank()) {
            terms.add(profile.getDepartment().trim());
        }
        if (terms.size() < limit) {
            addRoleWords(terms, profile);
        }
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
        boolean writesCode = notEmpty(profile.getProgrammingLanguages()) || containsFolded(terms, "spring")
                || containsFolded(terms, "react");
        String department = profile.getDepartment() == null ? "" : TextKit.fold(profile.getDepartment());
        if (writesCode || department.contains("bilgisayar") || department.contains("yazilim") || department.contains("bilisim")) {
            terms.add("yazılım");
        }
        if (department.contains("elektrik") || department.contains("elektronik")) {
            terms.add("elektronik");
        }
        if (profile.getKeywords() == null) {
            return;
        }
        for (String keyword : profile.getKeywords()) {
            String folded = TextKit.fold(keyword);
            if (folded.contains("full") && folded.contains("stack")) {
                terms.add("full stack");
            } else if (folded.equals("backend") || folded.equals("frontend")) {
                terms.add(keyword.trim());
            }
        }
    }

    private static boolean notEmpty(List<String> values) {
        return values != null && values.stream().anyMatch(value -> value != null && !value.isBlank());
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
