package com.isininis.source;

import com.isininis.domain.Enums;

import java.time.LocalDate;

public record FetchedJob(
        Enums.JobSource source,
        String externalId,
        String title,
        String organization,
        String city,
        String url,
        LocalDate publishedAt,
        LocalDate deadline,
        String summary,
        Enums.Sector sector,
        boolean municipality
) {
    public String haystack() {
        return (title == null ? "" : title) + "\n"
                + (organization == null ? "" : organization) + "\n"
                + (city == null ? "" : city) + "\n"
                + (summary == null ? "" : summary);
    }

    /** Unvan ve ilan metni. Şirket adı ile şehir meslek eşleşmesine katılmaz. */
    public String roleText() {
        return (title == null ? "" : title) + "\n"
                + (summary == null ? "" : summary);
    }
}
