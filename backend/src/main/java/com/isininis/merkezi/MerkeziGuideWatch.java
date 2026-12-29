package com.isininis.merkezi;

import com.isininis.domain.AppSetting;
import com.isininis.repo.AppSettingRepository;
import com.isininis.source.PageClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MerkeziGuideWatch {
    private static final Logger log = LoggerFactory.getLogger(MerkeziGuideWatch.class);
    private static final String HOME = "https://www.osym.gov.tr";
    private static final String INDEX = "https://www.osym.gov.tr/Home/KarsilamaSonrasiIndex";
    private static final Pattern HREF = Pattern.compile("href=[\"']([^\"']+)[\"'][^>]*(?:title=[\"']([^\"']+)[\"'])?[^>]*>([^<]{0,240})", Pattern.CASE_INSENSITIVE);
    private static final Pattern DUYURU = Pattern.compile("\"baslik\"\\s*:\\s*\"(.*?)\"\\s*,\\s*\"tarih\"\\s*:\\s*\"(.*?)\"\\s*,\\s*\"link\"\\s*:\\s*\"(.*?)\"", Pattern.CASE_INSENSITIVE);
    private static final String TITLE_KEY = "merkezi.pending.title";
    private static final String URL_KEY = "merkezi.pending.url";

    private final MerkeziCatalog catalog;
    private final AppSettingRepository settings;
    private final PageClient pages = new PageClient();

    public MerkeziGuideWatch(MerkeziCatalog catalog, AppSettingRepository settings) {
        this.catalog = catalog;
        this.settings = settings;
    }

    /** ÖSYM kılavuzu genelde mesai içinde çıkar. Günde dört kontrol erken görmeye yeter. */
    @Scheduled(cron = "0 20 8,12,16,20 * * *", zone = "Europe/Istanbul")
    public void scheduled() {
        check();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        check();
    }

    public Pending pending() {
        String title = value(TITLE_KEY);
        String url = value(URL_KEY);
        String current = catalog.current().guideUrl();
        String announcement = catalog.current().announcementUrl();
        if (url.isBlank() || url.equals(current) || url.equals(announcement)
                || url.contains("kpss-20263-saglik-bakanliginin-sozlesmeli")) {
            return Pending.none();
        }
        return new Pending(title, url);
    }

    public void check() {
        try {
            String html = pages.get(INDEX);
            if (html == null || html.isBlank()) {
                html = pages.get(HOME);
            }
            Found found = newestGuide(html);
            if (found == null) {
                log.info("ÖSYM sayfasında yeni merkezi atama kılavuzu yok.");
                return;
            }
            String current = catalog.current().guideUrl();
            String announcement = catalog.current().announcementUrl();
            if (found.url().equals(current) || found.url().equals(announcement)
                    || found.url().contains("kpss-20263-saglik-bakanliginin-sozlesmeli")) {
                clearPending();
                log.info("ÖSYM merkezi atama kılavuzu güncel: {}", found.url());
                return;
            }
            save(TITLE_KEY, found.title());
            save(URL_KEY, found.url());
            log.info("ÖSYM yeni merkezi atama kılavuzu görüldü: {} {}", found.title(), found.url());
        } catch (Exception ex) {
            log.warn("ÖSYM kılavuz kontrolü başarısız: {}", ex.toString());
        }
    }

    private Found newestGuide(String html) {
        if (html == null || html.isBlank()) {
            return null;
        }
        Found best = null;
        Set<String> seen = new LinkedHashSet<>();
        Matcher duyuru = DUYURU.matcher(html);
        while (duyuru.find()) {
            Found found = consider(duyuru.group(3), unescape(duyuru.group(1)), seen);
            if (found != null && best == null) {
                best = found;
            }
        }
        Matcher matcher = HREF.matcher(html);
        while (matcher.find()) {
            String href = matcher.group(1).trim();
            String title = matcher.group(2) == null ? "" : matcher.group(2);
            String text = matcher.group(3) == null ? "" : matcher.group(3);
            Found found = consider(href, unescape((title + " " + text).trim()), seen);
            if (found != null && best == null) {
                best = found;
            }
        }
        return best;
    }

    private Found consider(String href, String text, Set<String> seen) {
        String folded = (href + " " + text).toLowerCase(Locale.forLanguageTag("tr"));
        boolean kpss = folded.contains("kpss");
        boolean placement = folded.contains("yerleştirme") || folded.contains("yerlestirme")
                || folded.contains("tercih") || folded.contains("kılavuz") || folded.contains("kilavuz");
        boolean resultOnly = folded.contains("sonuç") || folded.contains("sonuc");
        if (!kpss || !placement || resultOnly) {
            return null;
        }
        String url = absolute(href);
        if (!seen.add(url)) {
            return null;
        }
        return new Found(text.isBlank() ? "KPSS yerleştirme kılavuzu" : text, url);
    }

    private String unescape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\u011F", "ğ").replace("\\u0131", "ı").replace("\\u015F", "ş")
                .replace("\\u00F6", "ö").replace("\\u00FC", "ü").replace("\\u00E7", "ç")
                .replace("&#x11F;", "ğ").replace("&amp;", "&")
                .replaceAll("\\s+", " ").trim();
    }

    private String absolute(String href) {
        if (href.startsWith("http://") || href.startsWith("https://")) {
            return href;
        }
        if (href.startsWith("/")) {
            return HOME + href;
        }
        return HOME + "/" + href;
    }

    private void clearPending() {
        save(TITLE_KEY, "");
        save(URL_KEY, "");
    }

    private String value(String key) {
        return settings.findById(key).map(AppSetting::getValue).orElse("");
    }

    private void save(String key, String value) {
        AppSetting row = settings.findById(key).orElseGet(AppSetting::new);
        row.setKey(key);
        row.setValue(value == null ? "" : value);
        settings.save(row);
    }

    public record Pending(String title, String url) {
        static Pending none() {
            return new Pending("", "");
        }
    }

    private record Found(String title, String url) {}
}
