package com.isininis.source;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.text.SafeUrls;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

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
            List<FetchedJob> list = keepPersonnel(enrichAll(new ArrayList<>(jobs.values())));
            return new SourceBatch(list, list.size(),
                    "Resmî Gazete ilan bölümünden " + list.size() + " personel duyurusu okundu.",
                    true);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return SourceBatch.failed("Resmî Gazete taraması yarıda kesildi.");
        } catch (Exception ex) {
            return SourceBatch.failed("resmigazete.gov.tr okunamadı: " + ex.getMessage());
        }
    }

    public static boolean personnelNotice(String title, String body) {
        String folded = TextKit.fold((title == null ? "" : title) + "\n" + (body == null ? "" : body));
        if (folded.contains("yasaklama") || folded.contains("ihalelere katilmak")) {
            return false;
        }
        return folded.contains("personel")
                || folded.contains("memur")
                || folded.contains("sozlesmeli")
                || folded.contains("isci alim")
                || folded.contains("surekli isci")
                || folded.contains("ogretim")
                || folded.contains("arastirma gorevlisi")
                || folded.contains("uzman yardimci")
                || folded.contains("akademik")
                || folded.contains("alim ilan")
                || folded.contains("alimi");
    }

    private List<FetchedJob> enrichAll(List<FetchedJob> jobs) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(6);
        try {
            List<Future<FetchedJob>> futures = new ArrayList<>();
            for (FetchedJob job : jobs) {
                futures.add(pool.submit(() -> enrich(job)));
            }
            pool.shutdown();
            pool.awaitTermination(50, TimeUnit.SECONDS);
            List<FetchedJob> enriched = new ArrayList<>();
            for (int i = 0; i < futures.size(); i++) {
                Future<FetchedJob> future = futures.get(i);
                if (future.isDone() && !future.isCancelled()) {
                    try {
                        enriched.add(future.get());
                        continue;
                    } catch (Exception ignored) {
                        // PDF okunamazsa indeks başlığıyla devam et.
                    }
                } else {
                    future.cancel(true);
                }
                enriched.add(jobs.get(i));
            }
            return enriched;
        } finally {
            pool.shutdownNow();
        }
    }

    private FetchedJob enrich(FetchedJob job) {
        if (!SafeUrls.httpsHost(job.url(), "www.resmigazete.gov.tr", "resmigazete.gov.tr")) {
            return job;
        }
        String body = PdfText.read(job.url(), 2);
        if (body.isBlank()) {
            return job;
        }
        return new FetchedJob(
                job.source(), job.externalId(),
                betterTitle(job.title(), body),
                job.organization(), job.city(), job.url(),
                job.publishedAt(), job.deadline(),
                TextKit.clip(body, 7000),
                job.sector(), job.municipality()
        );
    }

    private List<FetchedJob> keepPersonnel(List<FetchedJob> jobs) {
        List<FetchedJob> kept = new ArrayList<>();
        for (FetchedJob job : jobs) {
            if (personnelNotice(job.title(), job.summary())) {
                kept.add(job);
            }
        }
        return kept;
    }

    private FetchedJob toJob(Element link, LocalDate date, String stamp) {
        String href = link.absUrl("href");
        String title = TextKit.clip(link.text().replaceAll("\\s+", " ").trim(), 400);
        if (href.isBlank() || !SafeUrls.httpsHost(href, "www.resmigazete.gov.tr", "resmigazete.gov.tr")) {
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
