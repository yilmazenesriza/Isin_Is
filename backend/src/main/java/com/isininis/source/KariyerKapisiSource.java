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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Component
@Order(2)
public class KariyerKapisiSource implements ListingSource {
    private static final String API = "https://api.kariyerkapisi.gov.tr/api";
    private static final String ORIGIN = "https://kariyerkapisi.gov.tr";
    private static final String REFERER = "https://kariyerkapisi.gov.tr/isealim";

    private final ObjectMapper mapper;

    public KariyerKapisiSource(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Enums.JobSource kind() {
        return Enums.JobSource.KARIYER_KAPISI;
    }

    @Override
    public boolean enabledFor(Enums.Target target) {
        return target != Enums.Target.OZEL;
    }

    @Override
    public SourceBatch fetch(Profile profile) {
        try {
            PageClient client = new PageClient();
            JsonNode root = mapper.readTree(client.postJson(
                    API + "/ilan/GetIseAlimPage",
                    "{\"krM_ID\":0,\"searchText\":\"\",\"il\":\"0\",\"ilanTuru\":\"0\"}",
                    ORIGIN,
                    REFERER));
            JsonNode ads = root.path("searchIlan");
            if (!ads.isArray()) {
                return SourceBatch.failed("Kariyer Kapısı ilan listesi beklenen formatta gelmedi.");
            }
            List<JsonNode> openAds = new ArrayList<>();
            for (JsonNode ad : ads) {
                String title = ad.path("ilanBaslik").asText("");
                if (!title.isBlank() && !TextKit.fold(title).contains("iptal")) {
                    openAds.add(ad);
                }
            }
            List<JsonNode> positions = loadPositions(openAds);
            List<FetchedJob> jobs = new ArrayList<>();
            int opened = 0;
            for (int i = 0; i < openAds.size(); i++) {
                JsonNode ad = openAds.get(i);
                JsonNode rows = positions.get(i);
                if (rows != null && rows.isArray() && !rows.isEmpty()) {
                    jobs.add(toAnnouncement(ad, rows));
                    opened++;
                } else {
                    addParent(jobs, ad);
                }
            }
            return new SourceBatch(jobs, openAds.size(),
                    "Kariyer Kapısı'nda " + openAds.size() + " aktif ilan okundu. Başvuru metnindeki pozisyonlar "
                            + opened + " ilanda tarandı.",
                    true);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return SourceBatch.failed("Kariyer Kapısı taraması yarıda kesildi.");
        } catch (Exception ex) {
            return SourceBatch.failed("Kariyer Kapısı ilanları okunamadı: " + ex.getMessage());
        }
    }

    private List<JsonNode> loadPositions(List<JsonNode> ads) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Future<JsonNode>> futures = new ArrayList<>();
            for (JsonNode ad : ads) {
                String guid = ad.path("guid").asText("");
                futures.add(pool.submit(() -> readPositions(guid)));
            }
            pool.shutdown();
            pool.awaitTermination(40, TimeUnit.SECONDS);
            List<JsonNode> rows = new ArrayList<>();
            for (Future<JsonNode> future : futures) {
                if (future.isDone() && !future.isCancelled()) {
                    try {
                        rows.add(future.get());
                        continue;
                    } catch (Exception ignored) {
                        rows.add(mapper.createArrayNode());
                        continue;
                    }
                }
                future.cancel(true);
                rows.add(mapper.createArrayNode());
            }
            return rows;
        } finally {
            pool.shutdownNow();
        }
    }

    private JsonNode readPositions(String guid) {
        if (guid.isBlank()) {
            return mapper.createArrayNode();
        }
        try {
            PageClient client = new PageClient();
            return mapper.readTree(client.postJson(
                    API + "/altilan/GetAltIlanInfoByIlanIdPublic",
                    "{\"ilanGuid\":\"" + guid + "\"}",
                    ORIGIN,
                    REFERER));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return mapper.createArrayNode();
        } catch (Exception ex) {
            return mapper.createArrayNode();
        }
    }

    private FetchedJob toAnnouncement(JsonNode ad, JsonNode rows) {
        String organization = ad.path("kurumAdi").asText("");
        String guid = ad.path("guid").asText("");
        String title = ad.path("ilanBaslik").asText("");
        if (title.isBlank()) {
            title = organization + " personel alımı";
        }
        StringBuilder text = new StringBuilder(title).append('\n');
        String city = null;
        int kadro = 0;
        for (JsonNode position : rows) {
            String unvan = position.path("unvan").asText("").replaceAll("\\s+", " ").trim();
            if (unvan.isBlank()) {
                continue;
            }
            kadro++;
            text.append("### ").append(unvan).append('\n')
                    .append(plain(position.path("ilanMetni").asText(""))).append('\n');
            for (JsonNode quota : position.path("kontenjanList")) {
                String place = quota.path("il").asText("");
                text.append(place).append('\n');
                if (city == null) {
                    city = cityIn(place);
                }
            }
        }
        if (kadro > 1 && city == null) {
            city = "Çeşitli İller";
        }
        return new FetchedJob(
                Enums.JobSource.KARIYER_KAPISI,
                TextKit.clip(guid.isBlank() ? linkOf(ad, guid) : guid, 80),
                TextKit.clip(displayTitle(organization, title), 400),
                TextKit.clip(organization, 300),
                city,
                linkOf(ad, guid),
                date(ad.path("basTarih").asText(null)),
                date(ad.path("bitTarih").asText(null)),
                TextKit.clip(text.toString(), 7000),
                Enums.Sector.KAMU,
                TextKit.fold(organization).contains("belediye")
        );
    }

    /** Kurum adı başlıkta zaten varsa tekrar önekleme. */
    private String displayTitle(String organization, String title) {
        if (title == null || title.isBlank()) {
            return organization == null ? "" : organization;
        }
        if (organization == null || organization.isBlank()) {
            return title;
        }
        String foldedTitle = TextKit.fold(title);
        String foldedOrg = TextKit.fold(organization);
        if (foldedTitle.startsWith(foldedOrg) || foldedTitle.contains(foldedOrg)) {
            return title;
        }
        return organization + " - " + title;
    }

    private void addParent(List<FetchedJob> jobs, JsonNode ad) {
        String title = ad.path("ilanBaslik").asText("");
        String organization = ad.path("kurumAdi").asText("");
        String guid = ad.path("guid").asText("");
        String link = linkOf(ad, guid);
        jobs.add(new FetchedJob(
                Enums.JobSource.KARIYER_KAPISI,
                TextKit.clip(guid.isBlank() ? link : guid, 80),
                TextKit.clip(title, 400),
                TextKit.clip(organization, 300),
                null,
                link,
                date(ad.path("basTarih").asText(null)),
                date(ad.path("bitTarih").asText(null)),
                TextKit.clip(ad.path("ilanTuru").asText("") + " " + ad.path("birimAdi").asText(""), 7000),
                Enums.Sector.KAMU,
                TextKit.fold(organization).contains("belediye")
        ));
    }

    public static String announcementUrl(String guid) {
        if (guid == null || guid.isBlank()) {
            return "";
        }
        return ORIGIN + "/IlanDetay?i=" + guid.trim();
    }

    private String linkOf(JsonNode ad, String guid) {
        String detail = announcementUrl(guid);
        if (!detail.isBlank()) {
            return detail;
        }
        return ad.path("basvuruLinki").asText("").trim();
    }

    private String cityIn(String place) {
        for (String city : Cities.ALL) {
            if (TextKit.containsTerm(place, city)) {
                return city;
            }
        }
        return null;
    }

    private LocalDate date(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw).toLocalDate();
        } catch (RuntimeException ex) {
            try {
                return LocalDate.parse(raw.substring(0, Math.min(10, raw.length())));
            } catch (RuntimeException ignored) {
                return null;
            }
        }
    }

    private String plain(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace('\u00a0', ' ').replaceAll("\\[[^\\]]*]", " ").replaceAll("\\s+", " ").trim();
    }
}
