package com.isininis.query;

import com.isininis.domain.JobPosting;
import com.isininis.text.TextKit;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Aynı kamu ilanının farklı kaynaklardaki kopyalarını (KK + ilan.gov vb.) tanır.
 */
public final class ListingIdentity {
    private static final Set<String> TITLE_NOISE = Set.of(
            "ilan", "ilani", "alim", "alimi", "sozlesmeli", "personel", "yili", "yil",
            "kamu", "akademik", "sinav", "sinavlari", "basvuru", "duyuru", "hakkinda",
            "icin", "ile", "ve", "veya", "nolu", "sayili", "tarihli", "kadrolu", "kadro",
            "memur", "isci", "uzman", "yardimcisi", "4b", "4a", "b", "a", "tc", "t", "c"
    );

    private ListingIdentity() {}

    public static boolean sameAnnouncement(JobPosting left, JobPosting right) {
        if (left == null || right == null) {
            return false;
        }
        if (left.getId() != null && left.getId().equals(right.getId())) {
            return true;
        }
        String leftOrg = normOrg(left.getOrganization());
        String rightOrg = normOrg(right.getOrganization());
        if (!orgsMatch(leftOrg, rightOrg)) {
            return false;
        }
        Set<String> leftTokens = titleTokens(left.getTitle());
        Set<String> rightTokens = titleTokens(right.getTitle());
        if (leftTokens.isEmpty() || rightTokens.isEmpty()) {
            return false;
        }
        if (left.getSource() == right.getSource()) {
            String leftTitle = normTitle(left.getTitle());
            String rightTitle = normTitle(right.getTitle());
            return leftTitle.equals(rightTitle)
                    || (leftTitle.length() >= 28 && rightTitle.length() >= 28
                    && (leftTitle.contains(rightTitle) || rightTitle.contains(leftTitle)));
        }
        int shared = 0;
        for (String token : leftTokens) {
            if (rightTokens.contains(token)) {
                shared++;
            }
        }
        int smaller = Math.min(leftTokens.size(), rightTokens.size());
        return shared >= 2 && shared * 10 >= smaller * 6;
    }

    private static boolean orgsMatch(String left, String right) {
        if (left.isBlank() || right.isBlank()) {
            return false;
        }
        if (left.equals(right) || left.contains(right) || right.contains(left)) {
            return true;
        }
        Set<String> leftParts = significantOrgTokens(left);
        Set<String> rightParts = significantOrgTokens(right);
        if (leftParts.isEmpty() || rightParts.isEmpty()) {
            return false;
        }
        int shared = 0;
        for (String token : leftParts) {
            if (rightParts.contains(token)) {
                shared++;
            }
        }
        int smaller = Math.min(leftParts.size(), rightParts.size());
        return shared >= 2 && shared * 10 >= smaller * 7;
    }

    private static Set<String> significantOrgTokens(String org) {
        return Arrays.stream(org.split(" "))
                .map(String::trim)
                .filter(token -> token.length() >= 4)
                .filter(token -> !TITLE_NOISE.contains(token))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static Set<String> titleTokens(String title) {
        String folded = TextKit.fold(title == null ? "" : title)
                .replaceAll("\\d{1,2}\\.\\d{1,2}\\.\\d{4}", " ")
                .replaceAll("\\b20\\d{2}\\b", " ")
                .replaceAll("[^a-z0-9]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return Arrays.stream(folded.split(" "))
                .map(String::trim)
                .filter(token -> token.length() >= 3)
                .filter(token -> !TITLE_NOISE.contains(token))
                .filter(token -> !token.matches("\\d+"))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static String normTitle(String value) {
        return TextKit.fold(value)
                .replaceAll("\\d{1,2}\\.\\d{1,2}\\.\\d{4}", " ")
                .replaceAll("[^a-z0-9]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static String normOrg(String value) {
        String folded = TextKit.fold(value)
                .replaceAll("[^a-z0-9]+", " ")
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase(Locale.ROOT);
        if (folded.startsWith("ozel sektor") || folded.equals("kurum belirtilmemis")) {
            return "";
        }
        return folded;
    }
}
