package com.isininis.source;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.text.Cities;
import com.isininis.text.SafeUrls;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Order(7)
public class CsbYerelSource implements ListingSource {
    private static final String LIST = "https://yerelyonetimler.csb.gov.tr/duyurular";
    private static final Pattern ID = Pattern.compile("duyuru-(\\d+)");

    @Override
    public Enums.JobSource kind() {
        return Enums.JobSource.CSB_YEREL;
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
            Map<String, FetchedJob> jobs = new LinkedHashMap<>();
            for (int page = 1; page <= 3; page++) {
                String url = page == 1 ? LIST : LIST + "/" + page;
                Document doc = Jsoup.parse(client.get(url), url);
                for (Element link : doc.select("a.duyurular-wrapper[href]")) {
                    FetchedJob job = toJob(link);
                    if (job != null) {
                        jobs.putIfAbsent(job.externalId(), job);
                    }
                }
            }
            List<FetchedJob> list = new ArrayList<>(jobs.values());
            int enriched = 0;
            for (int i = 0; i < list.size() && enriched < 10; i++) {
                    FetchedJob job = list.get(i);
                try {
                    if (!SafeUrls.httpsHost(job.url(), "yerelyonetimler.csb.gov.tr")) {
                        continue;
                    }
                    Document detail = Jsoup.parse(client.get(job.url()), job.url());
                    String body = detail.select("article, .duyuru-detay, .content, main").text();
                    if (body.length() < 80) {
                        body = detail.body().text();
                    }
                    body = TextKit.clip(body.replaceAll("\\s+", " ").trim(), 7000);
                    if (body.length() > 80) {
                        list.set(i, new FetchedJob(job.source(), job.externalId(), job.title(), job.organization(),
                                job.city(), job.url(), job.publishedAt(), job.deadline(), body, job.sector(),
                                job.municipality()));
                        enriched++;
                    }
                } catch (Exception ignored) {
                    // detay açılamazsa başlık yeter
                }
            }
            return new SourceBatch(list, list.size(),
                    "ÇŞB Yerel Yönetimler duyurularından " + list.size() + " personel ilanı okundu"
                            + (enriched > 0 ? ", " + enriched + " detay metni alındı." : "."),
                    true);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return SourceBatch.failed("ÇŞB Yerel Yönetimler taraması yarıda kesildi.");
        } catch (Exception ex) {
            return SourceBatch.failed("yerelyonetimler.csb.gov.tr okunamadı: " + ex.getMessage());
        }
    }

    private FetchedJob toJob(Element link) {
        String href = link.absUrl("href");
        String title = TextKit.clip(link.text().replaceAll("\\s+", " ").trim(), 400);
        if (href.isBlank() || title.isBlank() || !SafeUrls.httpsHost(href, "yerelyonetimler.csb.gov.tr")) {
            return null;
        }
        String folded = TextKit.fold(title);
        if (folded.contains("iptal")) {
            return null;
        }
        if (!(folded.contains("personel") || folded.contains("memur") || folded.contains("zabita")
                || folded.contains("itfaiye") || folded.contains("alim") || folded.contains("alimi"))) {
            return null;
        }
        Matcher matcher = ID.matcher(href);
        String externalId = matcher.find() ? matcher.group(1) : TextKit.clip(href, 80);
        String city = null;
        for (String name : Cities.ALL) {
            if (TextKit.containsTerm(title, name)) {
                city = name;
                break;
            }
        }
        String organization = title;
        int cut = title.toLowerCase(java.util.Locale.ROOT).indexOf("belediye");
        if (cut > 0) {
            organization = TextKit.clip(title.substring(0, cut + "belediye".length()) + " Başkanlığı", 300);
        }
        return new FetchedJob(
                Enums.JobSource.CSB_YEREL,
                externalId,
                title,
                organization,
                city,
                href,
                null,
                null,
                title,
                Enums.Sector.KAMU,
                true
        );
    }
}
