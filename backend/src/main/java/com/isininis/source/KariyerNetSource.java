package com.isininis.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.text.TextKit;
import org.jsoup.Jsoup;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Order(6)
public class KariyerNetSource implements ListingSource {
    private static final String SEARCH = "https://candidatewebapigw.kariyer.net/search";
    private static final String DETAIL = "https://candidatewebapigw.kariyer.net/job?jobId=";
    private static final String SITE = "https://www.kariyer.net";

    private final ObjectMapper mapper;

    public KariyerNetSource(ObjectMapper mapper) {
        this.mapper = mapper;
    }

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
        List<String> terms = SearchTerms.from(profile, 24);
        if (terms.isEmpty()) {
            return SourceBatch.empty("Kariyer.net için meslek, yetenek, anahtar kelime veya deneyim özeti gerekli.");
        }
        try {
            PageClient client = new PageClient();
            Map<String, FetchedJob> jobs = new LinkedHashMap<>();
            String failure = null;
            for (String term : terms) {
                try {
                    JsonNode root = mapper.readTree(client.postJson(SEARCH, searchBody(term)));
                    JsonNode items = root.path("data").path("jobs").path("items");
                    if (!items.isArray()) {
                        failure = "ilan listesi beklenen formatta gelmedi";
                        continue;
                    }
                    for (JsonNode item : items) {
                        FetchedJob job = toJob(item);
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

    private String searchBody(String term) throws Exception {
        ObjectNode body = mapper.createObjectNode();
        body.put("currentPage", 1);
        body.put("size", 50);
        body.put("sortType", "SortByDate");
        body.put("sortDirection", "Descending");
        body.put("keyword", term);
        return mapper.writeValueAsString(body);
    }

    private FetchedJob toJob(JsonNode item) {
        String id = item.path("id").asText("");
        String title = item.path("title").asText("");
        if (id.isBlank() || title.isBlank()) {
            return null;
        }
        String href = item.path("jobUrl").asText("");
        String url = href.startsWith("https://") ? href : SITE + (href.startsWith("/") ? href : "/" + href);
        String city = item.path("locationText").asText("");
        if (city.isBlank() && item.path("locations").isArray() && item.path("locations").size() > 0) {
            city = item.path("locations").get(0).path("cityName").asText("");
        }
        return new FetchedJob(
                Enums.JobSource.KARIYER_NET,
                id,
                TextKit.clip(title, 300),
                TextKit.clip(item.path("companyName").asText(""), 200),
                city,
                url,
                published(item),
                null,
                TextKit.clip(listSummary(item), 1500),
                Enums.Sector.OZEL,
                false
        );
    }

    private void enrich(PageClient client, List<FetchedJob> jobs, List<String> terms) {
        int used = 0;
        for (int i = 0; i < jobs.size() && used < 8; i++) {
            FetchedJob job = jobs.get(i);
            boolean hit = terms.stream().anyMatch(term -> TextKit.containsTerm(job.title(), term));
            if (!hit) {
                continue;
            }
            try {
                JsonNode root = mapper.readTree(client.getJson(DETAIL + job.externalId()));
                JsonNode info = root.path("data").path("jobGeneralInformation");
                String html = info.path("qualifications").asText("");
                if (html.isBlank()) {
                    html = info.path("qualificationsWithHtml").asText("");
                }
                String text = html.isBlank() ? "" : Jsoup.parse(html).text();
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

    static LocalDate published(JsonNode item) {
        LocalDate posting = parseDate(item.path("postingDate").asText(""));
        if (posting != null) {
            return posting;
        }
        return parseDate(item.path("showTime").asText(""));
    }

    private static LocalDate parseDate(String raw) {
        if (raw == null || raw.length() < 10) {
            return null;
        }
        try {
            return LocalDate.parse(raw.substring(0, 10));
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private static String listSummary(JsonNode item) {
        StringBuilder text = new StringBuilder();
        append(text, item.path("workTypeText").asText(""));
        append(text, item.path("workModel").asText(""));
        if (item.path("sectors").isArray()) {
            for (JsonNode sector : item.path("sectors")) {
                append(text, sector.path("name").asText(""));
            }
        }
        return text.toString();
    }

    private static void append(StringBuilder text, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        if (!text.isEmpty()) {
            text.append(' ');
        }
        text.append(value.trim());
    }
}
