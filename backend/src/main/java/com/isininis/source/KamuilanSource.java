package com.isininis.source;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.text.SafeUrls;
import com.isininis.text.TextKit;
import com.isininis.text.TurkishDates;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
@Order(1)
public class KamuilanSource implements ListingSource {
    private static final String HOME = "https://kamuilan.sbb.gov.tr/";
    private static final int POOL_SIZE = 6;
    private static final int MAX_FETCHES_PER_RUN = 70;
    private static final int MAX_CACHE = 800;
    private static final int BUDGET_SECONDS = 32;
    private static final int PDF_PAGES = 4;
    private static final int SUMMARY_CHARS = 5000;

    private final Map<String, String> summaries = new ConcurrentHashMap<>();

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
            int enriched = enrich(list, profile);
            String message = list.size() + " güncel kamu ilanı okundu";
            if (enriched > 0) {
                message += ", " + enriched + " ilanın PDF metni okundu";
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
        if (!href.contains("ilanDetay") || !SafeUrls.httpsHost(href, "kamuilan.sbb.gov.tr")) {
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

    /**
     * Announcement bodies are PDFs that the site only serves with its own Referer. They are fetched in parallel
     * within a time budget; finished ones are cached so later runs pick up where this one stopped.
     */
    private int enrich(List<FetchedJob> jobs, Profile profile) {
        List<String> terms = SearchTerms.from(profile, 8);
        List<FetchedJob> pending = new ArrayList<>();
        for (FetchedJob job : jobs) {
            if (!summaries.containsKey(job.externalId())) {
                pending.add(job);
            }
        }
        // Listings that mention the profile's search terms go first.
        pending.sort(Comparator.comparing((FetchedJob job) -> mentions(job, terms) ? 0 : 1));
        if (pending.size() > MAX_FETCHES_PER_RUN) {
            pending = new ArrayList<>(pending.subList(0, MAX_FETCHES_PER_RUN));
        }
        if (summaries.size() > MAX_CACHE) {
            summaries.clear();
        }

        if (!pending.isEmpty()) {
            ExecutorService pool = Executors.newFixedThreadPool(POOL_SIZE);
            try {
                for (FetchedJob job : pending) {
                    pool.submit(() -> {
                        String text = readDocument(job);
                        if (text != null) {
                            summaries.put(job.externalId(), text);
                        }
                    });
                }
                pool.shutdown();
                pool.awaitTermination(BUDGET_SECONDS, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                pool.shutdownNow();
            }
        }

        int withText = 0;
        List<FetchedJob> updated = new ArrayList<>();
        for (FetchedJob job : jobs) {
            String summary = summaries.get(job.externalId());
            if (summary != null && !summary.isBlank()) {
                updated.add(copy(job, summary));
                withText++;
            } else {
                updated.add(job);
            }
        }
        jobs.clear();
        jobs.addAll(updated);
        return withText;
    }

    private boolean mentions(FetchedJob job, List<String> terms) {
        for (String term : terms) {
            if (TextKit.containsTerm(job.title() + " " + job.organization(), term)) {
                return true;
            }
        }
        return false;
    }

    /** PDF text; empty when the document has no usable text layer; null when it could not be fetched (retry later). */
    private String readDocument(FetchedJob job) {
        try {
            if (!SafeUrls.httpsHost(job.url(), "kamuilan.sbb.gov.tr")) {
                return null;
            }
            PageClient.Binary document = new PageClient().getBytes(job.url(), Map.of("Referer", HOME));
            if (!document.contentType().toLowerCase(Locale.ROOT).startsWith("application/pdf")) {
                return null;
            }
            String text = PdfText.fromBytes(document.body(), PDF_PAGES);
            return text.length() < 80 ? "" : TextKit.clip(text, SUMMARY_CHARS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception ex) {
            return null;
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
