package com.isininis.source;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.text.Cities;
import com.isininis.text.TextKit;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Order(5)
public class LinkedInSource implements ListingSource {
    @Override
    public Enums.JobSource kind() {
        return Enums.JobSource.LINKEDIN;
    }

    @Override
    public boolean enabledFor(Enums.Target target) {
        return target != Enums.Target.KAMU;
    }

    private static final int PAGE_LIMIT = 40;
    private static final int ENRICH_LIMIT = 8;

    @Override
    public SourceBatch fetch(Profile profile) {
        List<String> terms = SearchTerms.linkedIn(profile, 8);
        if (terms.isEmpty()) {
            return SourceBatch.empty("LinkedIn için meslek, yetenek, anahtar kelime veya deneyim özeti gerekli.");
        }
        try {
            PageClient client = new PageClient();
            Map<String, FetchedJob> jobs = new LinkedHashMap<>();
            String failure = null;
            boolean firstRequest = true;
            boolean limited = false;
            for (String term : terms) {
                int start = 0;
                while (start <= PAGE_LIMIT) {
                    try {
                        if (!firstRequest) {
                            Thread.sleep(1200);
                        }
                        firstRequest = false;
                        String url = "https://www.linkedin.com/jobs-guest/jobs/api/seeMoreJobPostings/search?keywords="
                                + PageClient.encode(term)
                                + "&location=Turkiye&geoId=102105699&f_TPR=r2592000&start=" + start;
                        Document doc = Jsoup.parse(client.get(url));
                        var cards = doc.select("div.job-search-card");
                        if (cards.isEmpty()) {
                            break;
                        }
                        for (Element card : cards) {
                            FetchedJob job = toJob(card);
                            if (job != null) {
                                jobs.putIfAbsent(job.externalId(), job);
                            }
                        }
                        start += cards.size();
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return SourceBatch.failed("LinkedIn taraması yarıda kesildi.");
                    } catch (Exception ex) {
                        failure = ex.getMessage();
                        if (failure != null && failure.contains("429")) {
                            limited = true;
                            break;
                        }
                        break;
                    }
                }
                if (limited) {
                    break;
                }
            }
            if (jobs.isEmpty()) {
                return SourceBatch.failed("LinkedIn açık ilan sayfası okunamadı: "
                        + (failure == null ? "ilan gelmedi" : failure));
            }
            List<FetchedJob> list = new ArrayList<>(jobs.values());
            enrich(client, list, terms);
            String message = "LinkedIn açık ilanlarında " + String.join(", ", terms) + " arandı.";
            if (limited) {
                message += " Devamı istek sınırı nedeniyle okunamadı.";
            }
            return new SourceBatch(list, list.size(), message, true);
        } catch (Exception ex) {
            return SourceBatch.failed("LinkedIn açık ilan sayfası okunamadı: " + ex.getMessage());
        }
    }

    private FetchedJob toJob(Element card) {
        String urn = card.attr("data-entity-urn");
        String id = urn.contains(":") ? urn.substring(urn.lastIndexOf(':') + 1) : urn;
        Element link = card.selectFirst("a.base-card__full-link");
        String href = link == null ? "" : link.attr("href");
        String title = text(card.selectFirst("h3.base-search-card__title"));
        String organization = text(card.selectFirst("h4.base-search-card__subtitle"));
        String city = text(card.selectFirst("span.job-search-card__location"));
        if (title.isBlank() || id.isBlank() || !Cities.looksTurkish(city)) {
            return null;
        }
        LocalDate published = null;
        Element time = card.selectFirst("time");
        if (time != null && !time.attr("datetime").isBlank()) {
            try {
                published = LocalDate.parse(time.attr("datetime"));
            } catch (RuntimeException ignored) {
                published = null;
            }
        }
        return new FetchedJob(Enums.JobSource.LINKEDIN, id, TextKit.clip(title, 300),
                TextKit.clip(organization, 200), city, href.isBlank() ? "https://www.linkedin.com/jobs/view/" + id : href,
                published, null, "", Enums.Sector.OZEL, false);
    }

    private void enrich(PageClient client, List<FetchedJob> jobs, List<String> terms) {
        int used = 0;
        for (int i = 0; i < jobs.size() && used < ENRICH_LIMIT; i++) {
            FetchedJob job = jobs.get(i);
            boolean hit = terms.stream().anyMatch(term -> TextKit.containsTerm(job.title(), term));
            if (!hit) {
                continue;
            }
            try {
                if (used > 0) {
                    Thread.sleep(800);
                }
                Document doc = Jsoup.parse(client.get("https://www.linkedin.com/jobs-guest/jobs/api/jobPosting/" + job.externalId()));
                Element body = doc.selectFirst("div.show-more-less-html__markup");
                String summary = body == null ? "" : body.text();
                Element criteria = doc.selectFirst("ul.description__job-criteria-list");
                if (criteria != null) {
                    summary = summary + " " + criteria.text();
                }
                if (!summary.isBlank()) {
                    jobs.set(i, copy(job, TextKit.clip(summary, 4000)));
                    used++;
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ignored) {
                // Başlık eşleşmesi yeterli kalır.
            }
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
