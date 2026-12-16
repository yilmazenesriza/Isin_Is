package com.isininis.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.text.Cities;
import com.isininis.text.TextKit;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ilan.gov.tr açık API: AdsByFilter + GetAdDetail.
 * Zorunlu başlık: {@code x-request-origin: IGT-UI} (aksi halde 403).
 * kamuilantakip kategori/8 (kamu-akademik-personel) + personel ats=5 kullanıyor.
 */
@Component
@Order(3)
public class IlanGovSource implements ListingSource {
    private static final String LIST = "https://www.ilan.gov.tr/api/api/services/app/Ad/AdsByFilter";
    private static final String DETAIL = "https://www.ilan.gov.tr/api/api/services/app/AdDetail/GetAdDetail?id=";
    private static final String PERSONEL_PAGE = "https://www.ilan.gov.tr/ilan/tum-ilanlar/personel-alimi?ats=5";
    private static final String CATEGORY_PAGE = "https://www.ilan.gov.tr/ilan/kategori/8/kamu-akademik-personel";
    private static final Map<String, String> IGT = Map.of(
            "x-request-origin", "IGT-UI",
            "x-requested-with", "XMLHttpRequest",
            "Origin", "https://www.ilan.gov.tr",
            "Referer", PERSONEL_PAGE
    );

    private final ObjectMapper mapper;

    public IlanGovSource(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Enums.JobSource kind() {
        return Enums.JobSource.ILAN_GOV;
    }

    @Override
    public boolean enabledFor(Enums.Target target) {
        return target != Enums.Target.OZEL;
    }

    @Override
    public boolean catalogCapable() {
        return true;
    }

    @Override
    public SourceBatch fetch(Profile profile) {
        try {
            PageClient client = new PageClient();
            client.get(PERSONEL_PAGE, IGT);
            Map<String, FetchedJob> jobs = new LinkedHashMap<>();
            int listed = pullPages(client, jobs, PERSONEL_PAGE, "{\"keys\":{\"ats\":[\"5\"]},\"skipCount\":%d,\"maxResultCount\":12}");
            try {
                client.get(CATEGORY_PAGE, Map.of(
                        "x-request-origin", "IGT-UI",
                        "x-requested-with", "XMLHttpRequest",
                        "Origin", "https://www.ilan.gov.tr",
                        "Referer", CATEGORY_PAGE
                ));
                listed += pullPages(client, jobs,
                        CATEGORY_PAGE,
                        "{\"keys\":{\"txv\":[\"8\"],\"ats\":[\"5\"]},\"skipCount\":%d,\"maxResultCount\":12}");
            } catch (Exception ignored) {
                // kategori listesi opsiyonel; personel listesi yeterli
            }
            int enriched = enrichDetails(client, jobs, 24);
            return new SourceBatch(new ArrayList<>(jobs.values()), jobs.size(),
                    "ilan.gov.tr: " + jobs.size() + " personel ilanı (" + listed + " sayfa satırı, "
                            + enriched + " detay zenginleştirildi).",
                    true);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return SourceBatch.failed("ilan.gov.tr taraması yarıda kesildi.");
        } catch (Exception ex) {
            return SourceBatch.failed("ilan.gov.tr okunamadı: " + ex.getMessage());
        }
    }

    private int pullPages(PageClient client, Map<String, FetchedJob> jobs, String referer, String bodyTemplate)
            throws Exception {
        int pages = 0;
        for (int page = 0; page < 8; page++) {
            String body = String.format(bodyTemplate, page * 12);
            JsonNode root = mapper.readTree(client.postJson(
                    LIST,
                    body,
                    "https://www.ilan.gov.tr",
                    referer,
                    "application/json-patch+json",
                    "text/plain"));
            JsonNode ads = root.path("result").path("ads");
            if (!ads.isArray() || ads.isEmpty()) {
                break;
            }
            pages++;
            for (JsonNode ad : ads) {
                FetchedJob job = toJob(ad);
                if (job != null) {
                    jobs.putIfAbsent(job.externalId(), job);
                }
            }
            if (ads.size() < 12) {
                break;
            }
        }
        return pages;
    }

    private int enrichDetails(PageClient client, Map<String, FetchedJob> jobs, int limit) {
        int count = 0;
        List<String> ids = new ArrayList<>(jobs.keySet());
        for (String id : ids) {
            if (count >= limit) {
                break;
            }
            FetchedJob current = jobs.get(id);
            if (current == null || (current.summary() != null && current.summary().length() > 400)) {
                continue;
            }
            try {
                String raw = client.get(DETAIL + id, IGT);
                JsonNode root = mapper.readTree(raw);
                if (!root.path("success").asBoolean(false)) {
                    continue;
                }
                JsonNode result = root.path("result");
                String html = result.path("content").asText("");
                String plain = stripHtml(html);
                if (plain.length() < 80) {
                    continue;
                }
                String city = Cities.normalize(firstNonBlank(
                        result.path("addressCityName").asText(""),
                        current.city()));
                jobs.put(id, new FetchedJob(
                        current.source(),
                        current.externalId(),
                        current.title(),
                        firstNonBlank(result.path("advertiserName").asText(""), current.organization()),
                        city,
                        current.url(),
                        current.publishedAt(),
                        current.deadline(),
                        TextKit.clip(plain, 7000),
                        current.sector(),
                        current.municipality()
                ));
                count++;
            } catch (Exception ignored) {
                // detay opsiyonel
            }
        }
        return count;
    }

    private FetchedJob toJob(JsonNode ad) {
        String title = ad.path("title").asText("");
        if (title.isBlank() || TextKit.fold(title).contains("iptal")) {
            return null;
        }
        String organization = ad.path("advertiserName").asText("");
        String city = Cities.normalize(ad.path("addressCityName").asText(""));
        String id = text(ad, "id");
        if (id.isBlank()) {
            id = text(ad, "adNo");
        }
        String url = text(ad, "urlStr");
        if (url.isBlank()) {
            url = text(ad, "url");
        }
        if (url.isBlank() && !id.isBlank()) {
            String slug = text(ad, "slugifyTitle");
            url = "/ilan/" + id + (slug.isBlank() ? "" : "/" + slug);
        }
        if (!url.isBlank() && !url.startsWith("http")) {
            url = "https://www.ilan.gov.tr" + (url.startsWith("/") ? url : "/" + url);
        }
        if (url.isBlank() || id.isBlank()) {
            return null;
        }
        String summary = firstNonBlank(
                joinFilters(ad.path("adTypeFilters")),
                joinFilters(ad.path("values")),
                text(ad, "adSourceName")
        );
        return new FetchedJob(
                Enums.JobSource.ILAN_GOV,
                TextKit.clip(id, 180),
                TextKit.clip(title, 400),
                TextKit.clip(organization, 300),
                city,
                url,
                parseDate(text(ad, "publishStartDate")),
                null,
                TextKit.clip(summary, 2000),
                Enums.Sector.KAMU,
                TextKit.fold(organization).contains("belediye")
        );
    }

    private String joinFilters(JsonNode filters) {
        if (filters == null || !filters.isArray()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (JsonNode filter : filters) {
            String key = filter.path("key").asText("");
            String value = filter.path("value").asText("");
            if (value.isBlank()) {
                continue;
            }
            if (!out.isEmpty()) {
                out.append('\n');
            }
            if (!key.isBlank()) {
                out.append(key).append(": ");
            }
            out.append(value);
        }
        return out.toString();
    }

    private String stripHtml(String html) {
        if (html == null || html.isBlank()) {
            return "";
        }
        return html
                .replaceAll("(?is)<script[^>]*>.*?</script>", " ")
                .replaceAll("(?is)<style[^>]*>.*?</style>", " ")
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</p>", "\n")
                .replaceAll("(?i)</tr>", "\n")
                .replaceAll("(?i)</li>", "\n")
                .replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replaceAll("[ \\t\\x0B\\f\\r]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private String text(JsonNode node, String field) {
        return node.path(field).asText("");
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(raw).toLocalDate();
        } catch (RuntimeException ex) {
            try {
                return LocalDate.parse(raw.substring(0, Math.min(10, raw.length())));
            } catch (RuntimeException ignored) {
                return null;
            }
        }
    }
}
