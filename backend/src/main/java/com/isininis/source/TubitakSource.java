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
@Order(9)
public class TubitakSource implements ListingSource {
    private static final String HOME = "https://kariyer.tubitak.gov.tr/";
    private static final String LIST = "https://kariyer.tubitak.gov.tr/anasayfa-ilan-listesi";

    @Override
    public Enums.JobSource kind() {
        return Enums.JobSource.TUBITAK;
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
            for (String url : List.of(LIST, HOME)) {
                Document doc = Jsoup.parse(client.get(url), url);
                for (Element link : doc.select("a[href]")) {
                    FetchedJob job = toJob(link);
                    if (job != null) {
                        jobs.putIfAbsent(job.externalId(), job);
                    }
                }
            }
            List<FetchedJob> list = new ArrayList<>(jobs.values());
            if (list.isEmpty()) {
                return new SourceBatch(list, 0,
                        "TÜBİTAK Kariyer sayfası uygulama kabuğu döndü; açık ilan bağlantısı okunamadı.",
                        true);
            }
            return new SourceBatch(list, list.size(),
                    "TÜBİTAK Kariyer'de " + list.size() + " ilan bağlantısı okundu.",
                    true);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return SourceBatch.failed("TÜBİTAK taraması yarıda kesildi.");
        } catch (Exception ex) {
            return SourceBatch.failed("kariyer.tubitak.gov.tr okunamadı: " + ex.getMessage());
        }
    }

    private FetchedJob toJob(Element link) {
        String href = link.absUrl("href");
        String title = TextKit.clip(link.text().replaceAll("\\s+", " ").trim(), 400);
        if (href.isBlank() || title.length() < 12) {
            return null;
        }
        if (!href.contains("tubitak.gov.tr")) {
            return null;
        }
        String folded = TextKit.fold(title + " " + href);
        if (!(folded.contains("ilan") || folded.contains("personel") || folded.contains("arastirmaci")
                || folded.contains("uzman") || folded.contains("basvuru"))) {
            return null;
        }
        return new FetchedJob(
                Enums.JobSource.TUBITAK,
                TextKit.clip(Integer.toHexString(href.hashCode()), 80),
                title,
                "TÜBİTAK",
                null,
                href,
                null,
                null,
                title,
                Enums.Sector.KAMU,
                false
        );
    }
}
