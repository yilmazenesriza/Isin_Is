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

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Order(4)
public class IskurSource implements ListingSource {
    private static final String PAGE = "https://esube.iskur.gov.tr/Istihdam/AcikIsIlanAra.aspx";
    private static final String KAMU = "https://www.iskur.gov.tr/ilanlar/kamu-memur-alim-ilanlari/";
    private static final Pattern POPUP = Pattern.compile("PopupJobDetails\\('([^']+)'\\s*,\\s*'([^']*)'");
    private static final Pattern CITY_SLUG = Pattern.compile("[^a-z0-9]+");
    private static final Pattern DAY = Pattern.compile("(\\d{1,2})\\.(\\d{1,2})\\.(\\d{4})");

    @Override
    public Enums.JobSource kind() {
        return Enums.JobSource.ISKUR;
    }

    @Override
    public boolean enabledFor(Enums.Target target) {
        return true;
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
            int memurCount = 0;
            int acikKamu = 0;
            int acikOzel = 0;
            if (profile.getTarget() != Enums.Target.OZEL) {
                memurCount = fetchKamuMemur(client, profile, jobs);
                acikKamu = fetchAcikIs(client, profile, jobs, true);
            }
            if (profile.getTarget() != Enums.Target.KAMU) {
                acikOzel = fetchAcikIs(client, profile, jobs, false);
            }
            List<String> meslekler = SearchTerms.occupations(profile, 5);
            String message = "İŞKUR: kamu memur listesi " + memurCount
                    + ", açık iş (kamu) " + acikKamu
                    + ", açık iş (özel) " + acikOzel + " ilan okundu.";
            if (!meslekler.isEmpty()) {
                message += " Meslek araması: " + String.join(", ", meslekler) + ".";
            }
            return new SourceBatch(new ArrayList<>(jobs.values()), jobs.size(), message, true);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return SourceBatch.failed("İŞKUR taraması yarıda kesildi.");
        } catch (Exception ex) {
            return SourceBatch.failed("İŞKUR okunamadı: " + ex.getMessage());
        }
    }

    private int fetchKamuMemur(PageClient client, Profile profile, Map<String, FetchedJob> jobs) throws Exception {
        Set<String> cities = new LinkedHashSet<>();
        if (profile.getPreferredCities() != null && !profile.getPreferredCities().isEmpty()) {
            cities.addAll(profile.getPreferredCities());
        } else {
            if (profile.getCity() != null && !profile.getCity().isBlank()) {
                cities.add(profile.getCity());
            }
            cities.add("Ankara");
            cities.add("İstanbul");
        }
        int before = jobs.size();
        for (String city : cities) {
            if (city == null || city.isBlank()) {
                continue;
            }
            String slug = CITY_SLUG.matcher(TextKit.fold(city)).replaceAll("");
            if (slug.isBlank()) {
                continue;
            }
            String url = KAMU + "?idId=" + slug + "&il=" + URLEncoder.encode(city, StandardCharsets.UTF_8);
            Document doc = Jsoup.parse(client.get(url), url);
            for (Element row : doc.select("tr.clickable-row")) {
                FetchedJob job = kamuRow(row, city);
                if (job != null) {
                    jobs.putIfAbsent(job.externalId(), job);
                }
            }
        }
        int enriched = 0;
        for (Map.Entry<String, FetchedJob> entry : List.copyOf(jobs.entrySet())) {
            if (enriched >= 10) {
                break;
            }
            FetchedJob job = entry.getValue();
            if (job.sector() != Enums.Sector.KAMU || job.url() == null || !job.url().endsWith(".pdf")
                    || !SafeUrls.httpsHost(job.url(), "www.iskur.gov.tr", "iskur.gov.tr", "esube.iskur.gov.tr")) {
                continue;
            }
            String body = PdfText.read(job.url(), 3);
            if (body.length() < 80) {
                continue;
            }
            jobs.put(entry.getKey(), new FetchedJob(
                    job.source(), job.externalId(), job.title(), job.organization(), job.city(), job.url(),
                    job.publishedAt(), job.deadline(), TextKit.clip(body, 7000), job.sector(), job.municipality()));
            enriched++;
        }
        return jobs.size() - before;
    }

    private FetchedJob kamuRow(Element row, String city) {
        String file = row.attr("data-file-url");
        Element link = row.selectFirst("a[href]");
        String title = "";
        if (link != null) {
            title = link.text().replace(" - PDF dosyasını aç", "").replaceAll("\\s+", " ").trim();
            if (file.isBlank()) {
                file = link.attr("abs:href");
            }
        }
        if (title.isBlank()) {
            title = row.text().replaceAll("\\s+", " ").trim();
        }
        if (title.isBlank() || TextKit.fold(title).contains("iptal")) {
            return null;
        }
        if (!file.startsWith("http")) {
            file = "https://www.iskur.gov.tr" + (file.startsWith("/") ? file : "/" + file);
        }
        if (!SafeUrls.httpsHost(file, "www.iskur.gov.tr", "iskur.gov.tr", "esube.iskur.gov.tr")) {
            return null;
        }
        LocalDate deadline = null;
        Element dateCell = row.selectFirst("td");
        if (dateCell != null) {
            Matcher day = DAY.matcher(dateCell.text());
            if (day.find()) {
                try {
                    deadline = LocalDate.of(
                            Integer.parseInt(day.group(3)),
                            Integer.parseInt(day.group(2)),
                            Integer.parseInt(day.group(1)));
                } catch (RuntimeException ignored) {
                    deadline = null;
                }
            }
        }
        String externalId = TextKit.clip(Integer.toHexString(file.hashCode()), 80);
        return new FetchedJob(
                Enums.JobSource.ISKUR,
                externalId,
                TextKit.clip(title, 400),
                organizationOf(title),
                city,
                file,
                null,
                deadline,
                TextKit.clip(title, 7000),
                Enums.Sector.KAMU,
                TextKit.fold(title).contains("belediye")
        );
    }

    private String organizationOf(String title) {
        String[] markers = {" Sözleşmeli", " Personel", " Uzman", " Müfettiş", " Alım", " Sınav"};
        for (String marker : markers) {
            int cut = title.indexOf(marker);
            if (cut > 8) {
                return TextKit.clip(title.substring(0, cut).trim(), 300);
            }
        }
        return TextKit.clip(title, 300);
    }

    private int fetchAcikIs(PageClient client, Profile profile, Map<String, FetchedJob> jobs, boolean kamu) throws Exception {
        List<String> terms = SearchTerms.occupations(profile, 5);
        if (terms.isEmpty()) {
            terms = SearchTerms.from(profile, 5);
        }
        if (terms.isEmpty()) {
            return 0;
        }
        Document formPage = Jsoup.parse(client.get(PAGE), PAGE);
        Element form = formPage.selectFirst("form");
        if (form == null) {
            return 0;
        }
        Map<String, String> fields = formFields(form);
        String keywordField = fields.keySet().stream()
                .filter(name -> {
                    String folded = TextKit.fold(name);
                    return folded.contains("meslek") || folded.contains("aranan") || folded.contains("kelime");
                })
                .findFirst()
                .orElse(null);
        if (keywordField == null) {
            return 0;
        }
        fields.put("ctl04$IsyeriTuruRadios", kamu ? "kamuRadio" : "ozelSektorRadio");
        fields.put("__EVENTTARGET", "ctl04$ctlAcikIsPageCommand$CommandItem_Search");
        int before = jobs.size();
        Enums.Sector sector = kamu ? Enums.Sector.KAMU : Enums.Sector.OZEL;
        for (String term : terms) {
            fields.put(keywordField, term);
            Document result = Jsoup.parse(client.postForm(PAGE, fields), PAGE);
            for (FetchedJob job : parseAcikIs(result, sector)) {
                jobs.putIfAbsent(job.externalId(), job);
            }
        }
        return jobs.size() - before;
    }

    private List<FetchedJob> parseAcikIs(Document doc, Enums.Sector sector) {
        List<FetchedJob> jobs = new ArrayList<>();
        for (Element row : doc.select("tr")) {
            String onclick = row.attr("onclick");
            Matcher matcher = POPUP.matcher(onclick);
            if (!matcher.find()) {
                continue;
            }
            String id = matcher.group(1);
            String title = row.text().replaceAll("\\s+", " ").trim();
            if (title.length() < 8) {
                continue;
            }
            String city = null;
            Matcher place = Pattern.compile("([A-ZÇĞİÖŞÜ][A-ZÇĞİÖŞÜa-zçğıöşü]+)\\s*/\\s*([A-ZÇĞİÖŞÜ][A-ZÇĞİÖŞÜa-zçğıöşü]+)").matcher(title);
            if (place.find()) {
                city = place.group(1);
            }
            jobs.add(new FetchedJob(
                    Enums.JobSource.ISKUR,
                    TextKit.clip((kamuKey(sector)) + id, 80),
                    TextKit.clip(title, 400),
                    sector == Enums.Sector.OZEL ? "Özel sektör" : "Kamu",
                    city,
                    PAGE + "?ilan=" + id,
                    null,
                    null,
                    TextKit.clip(title, 7000),
                    sector,
                    false
            ));
        }
        return jobs;
    }

    private String kamuKey(Enums.Sector sector) {
        return sector == Enums.Sector.KAMU ? "k:" : "o:";
    }

    private Map<String, String> formFields(Element form) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (Element input : form.select("input, select, textarea")) {
            String name = input.hasAttr("name") ? input.attr("name") : "";
            if (name.isBlank()) {
                continue;
            }
            String type = input.attr("type").toLowerCase(Locale.ROOT);
            if (type.equals("submit") || type.equals("button") || type.equals("image")) {
                continue;
            }
            if ((type.equals("radio") || type.equals("checkbox")) && !input.hasAttr("checked")) {
                continue;
            }
            if (input.tagName().equals("select")) {
                Element selected = input.selectFirst("option[selected]");
                fields.put(name, selected == null ? "" : selected.attr("value"));
            } else {
                fields.put(name, input.attr("value"));
            }
        }
        return fields;
    }
}
