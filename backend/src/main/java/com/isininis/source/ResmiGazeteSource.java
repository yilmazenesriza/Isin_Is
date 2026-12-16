package com.isininis.source;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.text.TextKit;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@Order(8)
public class ResmiGazeteSource implements ListingSource {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public Enums.JobSource kind() {
        return Enums.JobSource.RESMI_GAZETE;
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
            LocalDate day = LocalDate.now();
            for (int i = 0; i < 5; i++) {
                LocalDate date = day.minusDays(i);
                String stamp = DAY.format(date);
                String index = "https://www.resmigazete.gov.tr/ilanlar/eskiilanlar/"
                        + date.getYear() + "/" + String.format("%02d", date.getMonthValue())
                        + "/" + stamp + "-4.htm";
                try {
                    Document doc = Jsoup.parse(client.get(index), index);
                    for (Element link : doc.select("a[href$=.pdf]")) {
                        FetchedJob job = toJob(link, date, stamp);
                        if (job != null) {
                            jobs.putIfAbsent(job.externalId(), job);
                        }
                    }
                } catch (InterruptedException ex) {
                    throw ex;
                } catch (Exception ignored) {
                    // bazı günlerde 4. bölüm yok
                }
            }
            int enriched = 0;
            for (FetchedJob job : new ArrayList<>(jobs.values())) {
                if (enriched >= 12) {
                    break;
                }
                String body = PdfText.read(job.url(), 3);
                if (body.isBlank()) {
                    continue;
                }
                enriched++;
                jobs.put(job.externalId(), new FetchedJob(
                        job.source(), job.externalId(),
                        betterTitle(job.title(), body),
                        job.organization(), job.city(), job.url(),
                        job.publishedAt(), job.deadline(),
                        TextKit.clip(body, 7000),
                        job.sector(), job.municipality()
                ));
            }
            List<FetchedJob> list = new ArrayList<>(jobs.values());
            return new SourceBatch(list, list.size(),
                    "Resmî Gazete ilan bölümünden " + list.size() + " duyuru okundu"
                            + (enriched > 0 ? ", " + enriched + " PDF metni çıkarıldı." : "."),
                    true);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return SourceBatch.failed("Resmî Gazete taraması yarıda kesildi.");
        } catch (Exception ex) {
            return SourceBatch.failed("resmigazete.gov.tr okunamadı: " + ex.getMessage());
        }
    }

    private FetchedJob toJob(Element link, LocalDate date, String stamp) {
        String href = link.absUrl("href");
        String title = TextKit.clip(link.text().replaceAll("\\s+", " ").trim(), 400);
        if (href.isBlank()) {
            return null;
        }
        if (title.isBlank() || title.equalsIgnoreCase("pdf")) {
            Element row = link.closest("tr");
            if (row != null) {
                title = TextKit.clip(row.text().replaceAll("\\s+", " ").trim(), 400);
            }
        }
        if (title.isBlank()) {
            title = "Resmî Gazete personel ilanı " + stamp;
        }
        String file = href.substring(href.lastIndexOf('/') + 1);
        return new FetchedJob(
                Enums.JobSource.RESMI_GAZETE,
                TextKit.clip(file, 80),
                title,
                organizationOf(title),
                null,
                href,
                date,
                null,
                title,
                Enums.Sector.KAMU,
                TextKit.fold(title).contains("belediye")
        );
    }

    private String betterTitle(String title, String body) {
        String first = body.lines().map(String::trim).filter(line -> line.length() > 20).findFirst().orElse("");
        if (first.length() > 24 && first.length() < 180) {
            return TextKit.clip(first, 400);
        }
        return title;
    }

    private String organizationOf(String title) {
        String cleaned = title.replaceAll("(?i)\\s*ndan:?\\s*$", "").replaceAll("(?i)\\s*nden:?\\s*$", "").trim();
        String upper = cleaned.toUpperCase(Locale.ROOT);
        int cut = upper.indexOf(" SÖZLEŞMELİ");
        if (cut < 0) {
            cut = upper.indexOf(" PERSONEL");
        }
        if (cut < 0) {
            cut = upper.indexOf(" MEMUR");
        }
        if (cut > 8) {
            return TextKit.clip(cleaned.substring(0, cut).trim(), 300);
        }
        return TextKit.clip(cleaned, 300);
    }
}
