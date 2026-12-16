package com.isininis.source;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.text.TextKit;
import com.isininis.text.TurkishDates;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Order(1)
public class KamuilanSource implements ListingSource {
    private static final String HOME = "https://kamuilan.sbb.gov.tr/";

    @Override
    public Enums.JobSource kind() {
        return Enums.JobSource.KAMUILAN;
    }

    @Override
    public boolean enabledFor(Enums.Target target) {
        return target != Enums.Target.OZEL;
    }

    @Override
    public SourceBatch fetch(Profile profile) {
        try {
            PageClient client = new PageClient();
            Document doc = Jsoup.parse(client.get(HOME), HOME);
            Map<String, FetchedJob> jobs = new LinkedHashMap<>();
            for (Element link : doc.select("a.xx")) {
                FetchedJob job = toJob(link);
                if (job != null) {
                    jobs.putIfAbsent(job.externalId(), job);
                }
            }
            List<FetchedJob> list = new ArrayList<>(jobs.values());
            int enriched = enrich(client, list, profile);
            String message = list.size() + " güncel kamu ilanı okundu";
            if (enriched > 0) {
                message += ", " + enriched + " ilanın gövdesine bakıldı";
            }
            message += ". Belediye ve kurum alımları ile Resmi Gazete duyuruları bu listede.";
            return new SourceBatch(list, list.size(), message, true);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return SourceBatch.failed("Kamu ilan taraması yarıda kesildi.");
        } catch (Exception ex) {
            return SourceBatch.failed("kamuilan.sbb.gov.tr okunamadı: " + ex.getMessage());
        }
    }

    private FetchedJob toJob(Element link) {
        String href = link.attr("abs:href");
        if (!href.contains("ilanDetay")) {
            return null;
        }
        String organization = text(link.selectFirst("span.black, p.alt_p1"));
        Element titleNode = link.selectFirst("span.patrol, p.alt_p2");
        String title = titleNode == null ? "" : titleNode.ownText();
        if (title.isBlank() && titleNode != null) {
            title = titleNode.text();
        }
        title = title.replaceAll("\\s+", " ").trim();
        if (title.isBlank() || TextKit.fold(title).contains("iptal")) {
            return null;
        }
        String dateText = text(link.selectFirst("span.h5date, em"));
        TurkishDates.Range range = TurkishDates.parseRange(dateText);
        // kod= her istekte dönen şifreli token; aynı ilan her seferinde yeni externalId üretmesin.
        String stableId = stableKey(organization, title, range.end());
        boolean municipality = TextKit.fold(organization).contains("belediye");
        return new FetchedJob(
                Enums.JobSource.KAMUILAN,
                stableId,
                TextKit.clip(title, 400),
                TextKit.clip(organization, 300),
                null,
                href,
                range.start(),
                range.end(),
                "",
                Enums.Sector.KAMU,
                municipality
        );
    }

    private String stableKey(String organization, String title, java.time.LocalDate end) {
        String raw = TextKit.fold(organization) + "|" + TextKit.fold(title) + "|"
                + (end == null ? "" : end);
        return TextKit.clip("ki-" + Integer.toUnsignedString(raw.hashCode()), 80);
    }

    private int enrich(PageClient client, List<FetchedJob> jobs, Profile profile) {
        List<String> terms = SearchTerms.from(profile, 8);
        int used = 0;
        List<FetchedJob> updated = new ArrayList<>();
        for (FetchedJob job : jobs) {
            if (used >= 12 || !mentions(job, terms)) {
                updated.add(job);
                continue;
            }
            updated.add(withSummary(client, job));
            used++;
        }
        jobs.clear();
        jobs.addAll(updated);
        return used;
    }

    private boolean mentions(FetchedJob job, List<String> terms) {
        for (String term : terms) {
            if (TextKit.containsTerm(job.title() + " " + job.organization(), term)) {
                return true;
            }
        }
        return false;
    }

    private FetchedJob withSummary(PageClient client, FetchedJob job) {
        try {
            Document doc = Jsoup.parse(client.get(job.url()), job.url());
            String text = doc.body() == null ? "" : doc.body().text();
            if (text.length() < 180 || TextKit.fold(text).contains("sayfa bulunamadi")) {
                return job;
            }
            return copy(job, TextKit.clip(text, 4000));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return job;
        } catch (Exception ex) {
            return job;
        }
    }

    private FetchedJob copy(FetchedJob job, String summary) {
        return new FetchedJob(job.source(), job.externalId(), job.title(), job.organization(), job.city(),
                job.url(), job.publishedAt(), job.deadline(), summary, job.sector(), job.municipality());
    }

    private String text(Element element) {
        return element == null ? "" : element.text().replaceAll("\\s+", " ").trim();
    }
}
