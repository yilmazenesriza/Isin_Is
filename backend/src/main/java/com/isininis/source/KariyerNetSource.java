package com.isininis.source;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.text.TextKit;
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
@Order(6)
public class KariyerNetSource implements ListingSource {
    @Override
    public Enums.JobSource kind() {
        return Enums.JobSource.KARIYER_NET;
    }

    @Override
    public boolean enabledFor(Enums.Target target) {
        return target != Enums.Target.KAMU;
    }

    @Override
    public SourceBatch fetch(Profile profile) {
        List<String> terms = SearchTerms.from(profile, 6);
        if (terms.isEmpty()) {
            return SourceBatch.empty("Kariyer.net için yetenek, dil veya anahtar kelime gerekli.");
        }
        try {
            PageClient client = new PageClient();
            Map<String, FetchedJob> jobs = new LinkedHashMap<>();
            String failure = null;
            for (String term : terms) {
                try {
                    String url = "https://www.kariyer.net/is-ilanlari?kw=" + PageClient.encode(term);
                    Document doc = Jsoup.parse(client.get(url), "https://www.kariyer.net");
                    for (Element card : doc.select("div.job-list-card-item")) {
                        FetchedJob job = toJob(card);
                        if (job != null) {
                            jobs.putIfAbsent(job.externalId(), job);
                        }
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    return SourceBatch.failed("Kariyer.net taraması yarıda kesildi.");
                } catch (Exception ex) {
                    failure = ex.getMessage();
                }
            }
            if (jobs.isEmpty()) {
                return SourceBatch.failed("Kariyer.net okunamadı: " + (failure == null ? "ilan gelmedi" : failure));
            }
            List<FetchedJob> list = new ArrayList<>(jobs.values());
            enrich(client, list, terms);
            return new SourceBatch(list, list.size(),
                    "Kariyer.net ilanlarında " + String.join(", ", terms) + " arandı.", true);
        } catch (Exception ex) {
            return SourceBatch.failed("Kariyer.net okunamadı: " + ex.getMessage());
        }
    }

    private FetchedJob toJob(Element card) {
        String title = card.hasAttr("positionName") ? card.attr("positionName") : "";
        String city = card.attr("cityName");
        Element link = card.selectFirst("a[href*=/is-ilani/]");
        String href = link == null ? "" : link.attr("abs:href");
        if (href.isBlank() && link != null) {
            href = "https://www.kariyer.net" + link.attr("href");
        }
        String id = href.replaceAll(".*?(\\d+)$", "$1");
        if (title.isBlank() || id.isBlank() || id.equals(href)) {
            return null;
        }
        String organization = "";
        Element image = card.selectFirst("img[alt]");
        if (image != null) {
            organization = image.attr("alt");
        }
        String sectorName = card.attr("sectorName");
        String summary = sectorName == null ? "" : sectorName;
        return new FetchedJob(
                Enums.JobSource.KARIYER_NET,
                id,
                TextKit.clip(title, 300),
                TextKit.clip(organization, 200),
                city,
                href,
                null,
                null,
                summary,
                Enums.Sector.OZEL,
                false
        );
    }

    private void enrich(PageClient client, List<FetchedJob> jobs, List<String> terms) {
        int used = 0;
        for (int i = 0; i < jobs.size() && used < 8; i++) {
            FetchedJob job = jobs.get(i);
            boolean hit = terms.stream().anyMatch(term -> TextKit.containsTerm(job.title(), term));
            if (!hit || job.url() == null) {
                continue;
            }
            try {
                Document doc = Jsoup.parse(client.get(job.url()), job.url());
                Element body = doc.selectFirst("[data-test=job-description], .job-detail, #job-detail, article");
                String text = body == null ? "" : body.text();
                if (text.length() > 80) {
                    jobs.set(i, new FetchedJob(job.source(), job.externalId(), job.title(), job.organization(),
                            job.city(), job.url(), job.publishedAt(), job.deadline(), TextKit.clip(text, 4000),
                            job.sector(), job.municipality()));
                    used++;
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception ignored) {
                // Kart başlığı eşleşmesi durur.
            }
        }
    }
}
