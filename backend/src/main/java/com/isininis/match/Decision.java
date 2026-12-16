package com.isininis.match;

import java.util.List;

public record Decision(int score, List<Reason> reasons, boolean needsReview) {
    public static Decision none() {
        return new Decision(0, List.of(), false);
    }

    public static Decision match(int score, List<Reason> reasons, boolean needsReview) {
        return new Decision(score, List.copyOf(reasons), needsReview);
    }

    public boolean listed() {
        return score >= 28 && !reasons.isEmpty();
    }

    public String verdict() {
        if (!listed()) {
            return null;
        }
        return needsReview ? "KONTROL" : "UYGUN";
    }
}
