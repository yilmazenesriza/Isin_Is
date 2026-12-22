package com.isininis.match;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.source.FetchedJob;
import com.isininis.source.SearchTerms;
import com.isininis.text.Cities;
import com.isininis.text.TextKit;
import com.isininis.text.TurkishDates;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class CriteriaMatcher {
    private static final Pattern AGE_UNDER = Pattern.compile("(\\d{2})\\s*yasini\\s*doldurmamis");
    private static final Pattern AGE_FROM = Pattern.compile("(\\d{2})\\s*yasindan\\s*gun");
    private static final Pattern AGE_RANGE = Pattern.compile("(\\d{2})\\s*-\\s*(\\d{2})\\s*yas");
    private static final Pattern MIN_YEARS = Pattern.compile("en az\\s*(\\d{1,2})\\s*yil");
    private static final Pattern KPSS_TYPE = Pattern.compile("(?:kpss\\s*)?p\\s*(\\d{1,2})(?!\\d)");
    private static final Pattern KPSS_SCORE_AFTER = Pattern.compile(
            "(\\d{2,3})\\s*(?:ve\\s+(?:uzeri|daha\\s+yuksek|daha\\s+fazla)|puandan\\s+az\\s+olmamak|puan)");
    private static final Pattern KPSS_SCORE_BEFORE = Pattern.compile(
            "(?:en\\s+az|taban\\s+puan[i]?)\\s*[:=\\-]?\\s*(\\d{2,3})");
    private static final int KPSS_WINDOW = 220;

    public Decision evaluate(Profile profile, FetchedJob job) {
        String hay = job.haystack();
        String role = job.roleText();
        String title = job.title() == null ? "" : job.title();
        String folded = TextKit.fold(hay);
        if (folded.contains("iptal edil")) {
            return Decision.none();
        }
        if (!Cities.allowed(profile.getPreferredCities(), job.city(), hay)) {
            return Decision.none();
        }
        boolean disabilityJob = disabilityListing(job);
        if (disabilityJob && !profile.hasDisabilityReport()) {
            return Decision.none();
        }

        List<Reason> reasons = new ArrayList<>();
        if (blockedByAge(profile, folded)
                || blockedByEducation(profile, folded) || blockedByExperience(profile, folded)
                || blockedByKpss(profile, folded)) {
            return Decision.none();
        }

        Set<String> claimedTerms = new HashSet<>();
        int skillHits = addTermReasons(reasons, "YETENEK", profile.skillSignals(), role, title, "ilanında geçiyor", claimedTerms);
        boolean department = addDepartment(reasons, profile, role, title);
        int occupationHits = addOccupationReasons(reasons, profile, role, title);
        int keywordHits = addTermReasons(reasons, "KELIME", profile.getKeywords(), role, title, "ilanında geçiyor", claimedTerms);
        int summaryHits = addTermReasons(reasons, "DENEYIM", SearchTerms.experience(profile), role, title, "deneyim özetinle örtüşüyor", claimedTerms);
        boolean kpss = addKpss(reasons, profile, folded);
        boolean education = addEducation(reasons, profile, folded);
        boolean experience = addExperience(reasons, profile, folded);
        boolean age = addAge(reasons, profile, folded);
        boolean city = addCity(reasons, profile, job);
        boolean disability = addDisability(reasons, profile, disabilityJob);

        if (skillHits + keywordHits + occupationHits + summaryHits == 0 && !department) {
            return Decision.none();
        }

        int score = 0;
        if (skillHits > 0) {
            score += 30 + Math.min(18, (skillHits - 1) * 8);
        }
        if (department) {
            score += 32;
        }
        if (occupationHits > 0) {
            score += 34 + Math.min(12, (occupationHits - 1) * 6);
        }
        if (keywordHits > 0) {
            score += 28;
        }
        if (summaryHits > 0) {
            score += 28;
        }
        if (kpss) {
            score += 32;
        }
        if (education) {
            score += 8;
        }
        if (experience) {
            score += 8;
        }
        if (city) {
            score += 8;
        }
        if (age) {
            score += 6;
        }
        if (disability) {
            score += 8;
        }
        boolean licenseOk = addLicense(reasons, profile, folded);
        boolean ydsOk = addYds(reasons, profile, folded);
        if (licenseOk) {
            score += 10;
        }
        if (ydsOk) {
            score += 10;
        }
        boolean genderReview = mentionsGender(folded);
        boolean extraReview = needsManualCheck(folded, profile);
        if (genderReview) {
            reasons.add(new Reason("KONTROL", "Kontrol gerekli",
                    "İlanda cinsiyet şartı geçiyor. Eşleştirme cinsiyete göre eleme yapmaz; şartı ilanın kendi sayfasından kontrol et."));
        }
        if (extraReview) {
            reasons.add(new Reason("KONTROL", "Kontrol gerekli",
                    "İlanda ehliyet, sertifika, ruhsat veya benzeri ek şart var; profilde doğrulanamadı."));
        }
        return Decision.match(Math.min(100, score), reasons, genderReview || extraReview);
    }

    private boolean disabilityListing(FetchedJob job) {
        String text = (job.title() == null ? "" : job.title()) + "\n"
                + (job.organization() == null ? "" : job.organization()) + "\n"
                + (job.summary() == null ? "" : job.summary()) + "\n"
                + (job.url() == null ? "" : job.url());
        String folded = TextKit.fold(text);
        return folded.contains("engelli") || folded.contains("engelsiz") || folded.contains("engellilik");
    }

    private boolean addDisability(List<Reason> reasons, Profile profile, boolean disabilityJob) {
        if (!disabilityJob || !profile.hasDisabilityReport()) {
            return false;
        }
        reasons.add(new Reason("ENGELLI", "Engelli raporu",
                "İlan engelli aday arıyor · engelli raporun işaretli."));
        return true;
    }

    private boolean addLicense(List<Reason> reasons, Profile profile, String folded) {
        if (profile.getLicenses() == null || profile.getLicenses().isEmpty()) {
            return false;
        }
        if (!(folded.contains("ehliyet") || folded.contains("surucu belgesi"))) {
            return false;
        }
        for (String license : profile.getLicenses()) {
            if (license == null || license.isBlank()) {
                continue;
            }
            String token = license.trim().toUpperCase(java.util.Locale.ROOT);
            if (folded.contains(TextKit.fold(token + " sinif"))
                    || folded.contains(TextKit.fold(token + " ehliyet"))
                    || folded.matches("(?s).*\\b" + Pattern.quote(token.toLowerCase(java.util.Locale.ROOT)) + "\\b.*")
                    || TextKit.containsTerm(folded, token)) {
                reasons.add(new Reason("EHLIYET", "Ehliyet",
                        "İlanın sürücü belgesi şartı «" + token + "» ile karşılanıyor."));
                return true;
            }
        }
        return false;
    }

    private boolean addYds(List<Reason> reasons, Profile profile, String folded) {
        Double score = profile.getYdsScore();
        if (score == null) {
            return false;
        }
        if (!(folded.contains("yds") || folded.contains("yokdil") || folded.contains("e-yds") || folded.contains("eyds"))) {
            return false;
        }
        Matcher matcher = Pattern.compile("(?:yds|yokdil|e-yds|eyds)[^\\d]{0,24}(\\d{2,3})").matcher(folded);
        int required = 0;
        while (matcher.find()) {
            required = Math.max(required, Integer.parseInt(matcher.group(1)));
        }
        if (required > 0 && score < required) {
            return false;
        }
        reasons.add(new Reason("YDS", "YDS",
                required > 0
                        ? "YDS en az " + required + " · puanın " + score
                        : "İlanda YDS/YÖKDİL şartı var · puanın " + score));
        return true;
    }

    private boolean mentionsGender(String folded) {
        return TextKit.containsTerm(folded, "kadin")
                || TextKit.containsTerm(folded, "bayan")
                || TextKit.containsTerm(folded, "erkek");
    }

    private boolean needsManualCheck(String folded, Profile profile) {
        boolean licenseMention = folded.contains("ehliyet") || folded.contains("surucu belgesi");
        boolean extra = (licenseMention && profile.getLicenses() == null)
                || folded.contains("sertifika")
                || folded.contains("ruhsatname")
                || folded.contains("ruhsat")
                || folded.contains("boyu")
                || folded.contains("silahli")
                || folded.contains("ozel guvenlik");
        return extra;
    }

    private int addTermReasons(List<Reason> reasons, String code, List<String> terms, String hay, String title,
                               String tail, Set<String> claimedTerms) {
        if (terms == null) {
            return 0;
        }
        int hits = 0;
        for (String term : terms) {
            if (hits >= 2) {
                break;
            }
            if (genericTerm(term) && weakDevelopmentTitle(title, term)) {
                continue;
            }
            String scope = genericTerm(term) ? title : hay;
            String matched = TextKit.containsTerm(scope, term) ? term : aliasHit(scope, term);
            if (matched == null) {
                continue;
            }
            String folded = TextKit.fold(matched);
            if (claimedTerms.contains(folded) || genericExperienceTerm(code, folded)) {
                continue;
            }
            claimedTerms.add(folded);
            hits++;
            String where = TextKit.containsTerm(title, matched) ? "Başlıkta" : "Metinde";
            String quote = TextKit.snippet(hay, matched);
            String detail = quote.isBlank()
                    ? where + " «" + matched + "» " + tail + "."
                    : where + " «" + matched + "» var: " + quote;
            reasons.add(new Reason(code, matched, TextKit.clip(detail, 280)));
        }
        return hits;
    }

    private String aliasHit(String hay, String term) {
        String folded = TextKit.fold(term);
        List<String> aliases = new ArrayList<>();
        if (folded.equals("software") || folded.equals("developer") || folded.equals("yazilim")) {
            aliases.add("yazilim");
            aliases.add("yazilimci");
        }
        if (folded.equals("developer")) {
            aliases.add("gelistirici");
        }
        if (folded.contains("full") && folded.contains("stack")) {
            aliases.add("fullstack");
        }
        if (folded.equals("hbys")) {
            aliases.add("hastane bilgi");
            aliases.add("hastane bilgi yonetim");
            aliases.add("saglik bilisim");
        }
        for (String alias : aliases) {
            if (TextKit.containsTerm(hay, alias)) {
                return alias;
            }
        }
        return null;
    }

    private int addOccupationReasons(List<Reason> reasons, Profile profile, String hay, String title) {
        if (profile.getOccupations() == null) {
            return 0;
        }
        int hits = 0;
        for (String occupation : profile.getOccupations()) {
            if (hits >= 3 || occupation == null || occupation.isBlank()) {
                continue;
            }
            String trimmed = occupation.trim();
            if (TextKit.containsTerm(hay, trimmed) || TextKit.tokenStartsWith(hay, stem(trimmed))) {
                reasons.add(new Reason("MESLEK", trimmed, "İlan unvanı/metni «" + trimmed + "» mesleğinle örtüşüyor."));
                hits++;
                continue;
            }
            for (String alias : aliases(trimmed)) {
                String scope = genericTerm(alias) ? title : hay;
                if (wordPresent(scope, alias)) {
                    reasons.add(new Reason("MESLEK", trimmed,
                            "«" + trimmed + "» için ilanda «" + alias + "» geçiyor."));
                    hits++;
                    break;
                }
            }
        }
        return hits;
    }

    private boolean addDepartment(List<Reason> reasons, Profile profile, String hay, String title) {
        String department = profile.getDepartment();
        if (department == null || department.isBlank()) {
            return false;
        }
        if (TextKit.containsTerm(hay, department) || TextKit.tokenStartsWith(hay, stem(department))) {
            reasons.add(new Reason("BOLUM", "Bölüm", "İlan, «" + department.trim() + "» bölümünle örtüşüyor."));
            return true;
        }
        for (String word : department.split("[^\\p{L}]+")) {
            String token = stem(word);
            if (token.length() < 6 || GENERIC_DEPARTMENT.contains(token)) {
                continue;
            }
            String scope = genericTerm(token) ? title : hay;
            if (wordPresent(scope, token)) {
                reasons.add(new Reason("BOLUM", "Bölüm",
                        "«" + department.trim() + "» için ilanda «" + word + "» geçiyor."));
                return true;
            }
        }
        for (String alias : aliases(department)) {
            String scope = genericTerm(alias) ? title : hay;
            if (wordPresent(scope, alias)) {
                reasons.add(new Reason("BOLUM", "Bölüm",
                        "«" + department.trim() + "» bölümüne yakın ifade: «" + alias + "»."));
                return true;
            }
        }
        return false;
    }

    private static final Set<String> GENERIC_TERMS = Set.of(
            "yazilim", "yazilimci", "bilisim", "gelistirme", "gelistirici", "software", "developer",
            "programci", "elektronik", "elektrik", "bilgisayar", "saglik", "bilgi", "sistem", "sistemleri"
    );

    private boolean genericTerm(String term) {
        return GENERIC_TERMS.contains(TextKit.fold(term).trim());
    }

    private boolean genericExperienceTerm(String code, String folded) {
        return "DENEYIM".equals(code) && GENERIC_TERMS.contains(folded);
    }

    private boolean weakDevelopmentTitle(String title, String term) {
        if (!"gelistirme".equals(TextKit.fold(term).trim())) {
            return false;
        }
        String folded = TextKit.fold(title);
        boolean software = folded.contains("yazilim") || folded.contains("software")
                || folded.contains("developer") || folded.contains("gelistirici");
        boolean other = folded.contains("satis") || folded.contains("pazarlama")
                || folded.contains("is gelistirme") || folded.contains("musteri");
        return other && !software;
    }

    /**
     * "bilgisayar" alone shows up in unrelated sentences of long announcement bodies ("KPSS sonuç belgesinin
     * bilgisayar çıktısı"), so it only counts when it is part of a role or field name.
     */
    private static final Pattern COMPUTER_ROLE = Pattern.compile(
            "\\bbilgisayar\\s+(muhendis|programci|isletmen|bilim|teknolog|sistem|teknik|destek|operator|uzman|donanim|ag\\b)");

    private static final Pattern ELECTRIC_ROLE = Pattern.compile(
            "\\b(elektrik[-\\s]*elektronik|elektronik\\s+(muhendis|teknisyen|tekniker|haberlesme)|elektrik\\s+(muhendis|teknisyen|tekniker))");

    private boolean wordPresent(String hay, String word) {
        String foldedWord = TextKit.fold(word).trim();
        String foldedHay = TextKit.fold(hay);
        if ("bilgisayar".equals(foldedWord)) {
            return COMPUTER_ROLE.matcher(foldedHay).find();
        }
        if ("elektronik".equals(foldedWord) || "elektrik".equals(foldedWord)) {
            return ELECTRIC_ROLE.matcher(foldedHay).find();
        }
        return TextKit.containsTerm(hay, word) || TextKit.tokenStartsWith(hay, word);
    }
    private static final Set<String> GENERIC_DEPARTMENT = Set.of(
            "muhendis", "muhendislik", "muhendisi", "fakult", "fakulte", "bolum", "lisans", "mezun", "universite"
    );

    private List<String> aliases(String department) {
        String folded = TextKit.fold(department);
        List<String> aliases = new ArrayList<>();
        if (folded.contains("bilgisayar") || folded.contains("yazilim") || folded.contains("bilisim")
                || folded.contains("gelistirici") || folded.contains("software") || folded.contains("developer")) {
            aliases.add("yazilim");
            aliases.add("yazilimci");
            aliases.add("gelistirici");
            aliases.add("bilgisayar");
            aliases.add("bilisim");
            aliases.add("software");
            aliases.add("developer");
            aliases.add("programci");
            aliases.add("full stack");
            aliases.add("backend");
            aliases.add("frontend");
            aliases.add("bilgi islem");
            aliases.add("bilgi teknolojileri");
            aliases.add("hbys");
        }
        if (folded.contains("elektrik") || folded.contains("elektronik")) {
            aliases.add("elektronik");
            aliases.add("elektrik");
        }
        if (folded.contains("endustri")) {
            aliases.add("endustri");
        }
        if (folded.contains("hemsire")) {
            aliases.add("hemsire");
        }
        if (folded.contains("ogretmen")) {
            aliases.add("ogretmen");
        }
        if (folded.contains("muhasebe")) {
            aliases.add("muhasebe");
            aliases.add("muhasebeci");
        }
        if (folded.contains("sofor") || folded.contains("surucu")) {
            aliases.add("sofor");
        }
        if (folded.contains("asci")) {
            aliases.add("asci");
        }
        if (folded.contains("eczaci")) {
            aliases.add("eczaci");
        }
        return aliases;
    }

    private String stem(String word) {
        String folded = TextKit.fold(word).trim();
        for (String suffix : List.of("ligi", "lugu", "luk", "lik", "su", "si")) {
            if (folded.endsWith(suffix) && folded.length() - suffix.length() >= 6) {
                return folded.substring(0, folded.length() - suffix.length());
            }
        }
        return folded;
    }

    private boolean addKpss(List<Reason> reasons, Profile profile, String folded) {
        if (!mentionsKpss(folded)) {
            return false;
        }
        Integer required = requiredKpss(folded);
        Double score = scoreFor(profile, folded);
        if (required != null && score != null && score >= required) {
            reasons.add(new Reason("KPSS", "KPSS",
                    "KPSS en az " + required + " · puanın " + score));
            return true;
        }
        if (required == null && score != null && folded.contains("kpss")) {
            reasons.add(new Reason("KPSS", "KPSS",
                    "KPSS şartı var · puanın " + score));
            return true;
        }
        return false;
    }

    private boolean blockedByKpss(Profile profile, String folded) {
        Integer required = requiredKpss(folded);
        Double score = scoreFor(profile, folded);
        return required != null && score != null && score < required;
    }

    private boolean mentionsKpss(String folded) {
        if (folded.contains("kpss")) {
            return true;
        }
        Matcher types = KPSS_TYPE.matcher(folded);
        while (types.find()) {
            int type = clampScore(types.group(1));
            if (type == 1 || type == 2 || type == 3 || type == 93 || type == 94) {
                return true;
            }
        }
        return false;
    }

    private Integer requiredKpss(String folded) {
        int lowest = 101;
        lowest = collectKpssBars(folded, KPSS_SCORE_AFTER, lowest);
        lowest = collectKpssBars(folded, KPSS_SCORE_BEFORE, lowest);
        return lowest >= 45 && lowest <= 100 ? lowest : null;
    }

    private int collectKpssBars(String folded, Pattern pattern, int lowest) {
        Matcher matcher = pattern.matcher(folded);
        while (matcher.find()) {
            int value = clampScore(matcher.group(1));
            if (value < 45 || value > 100 || kpssTypeNumber(folded, matcher.start(1))) {
                continue;
            }
            if (!kpssScoreContext(folded, matcher.start(1), matcher.end(1))) {
                continue;
            }
            lowest = Math.min(lowest, value);
        }
        return lowest;
    }

    /** KPSSP48 / P3 gibi puan türü numarası taban puan değildir. */
    private boolean kpssTypeNumber(String folded, int start) {
        int i = start - 1;
        while (i >= 0 && folded.charAt(i) == ' ') {
            i--;
        }
        return i >= 0 && folded.charAt(i) == 'p';
    }

    private boolean kpssScoreContext(String folded, int start, int end) {
        int kpssAt = nearestToken(folded, "kpss", start, end);
        if (kpssAt < 0) {
            Matcher types = KPSS_TYPE.matcher(folded);
            int best = Integer.MAX_VALUE;
            while (types.find()) {
                int type = clampScore(types.group(1));
                if (type != 1 && type != 2 && type != 3 && type != 93 && type != 94) {
                    continue;
                }
                int dist = distance(types.start(), types.end(), start, end);
                if (dist < best) {
                    best = dist;
                    kpssAt = types.start();
                }
            }
            if (kpssAt < 0 || best > KPSS_WINDOW) {
                return false;
            }
        } else if (distance(kpssAt, kpssAt + 4, start, end) > KPSS_WINDOW) {
            return false;
        }
        int languageAt = nearestLanguageExam(folded, start, end);
        return languageAt < 0 || distance(languageAt, languageAt + 3, start, end)
                >= distance(kpssAt, kpssAt + 4, start, end);
    }

    private int nearestLanguageExam(String folded, int start, int end) {
        int bestAt = -1;
        int best = Integer.MAX_VALUE;
        for (String token : List.of("yds", "yokdil", "e-yds", "eyds")) {
            int at = nearestToken(folded, token, start, end);
            if (at < 0) {
                continue;
            }
            int dist = distance(at, at + token.length(), start, end);
            if (dist < best) {
                best = dist;
                bestAt = at;
            }
        }
        return bestAt;
    }

    private int nearestToken(String folded, String token, int start, int end) {
        int bestAt = -1;
        int best = Integer.MAX_VALUE;
        int from = 0;
        while (from < folded.length()) {
            int at = folded.indexOf(token, from);
            if (at < 0) {
                break;
            }
            int dist = distance(at, at + token.length(), start, end);
            if (dist < best) {
                best = dist;
                bestAt = at;
            }
            from = at + 1;
        }
        return bestAt;
    }

    private int distance(int leftStart, int leftEnd, int rightStart, int rightEnd) {
        if (leftEnd < rightStart) {
            return rightStart - leftEnd;
        }
        if (rightEnd < leftStart) {
            return leftStart - rightEnd;
        }
        return 0;
    }

    private int clampScore(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private Double scoreFor(Profile profile, String folded) {
        if (mentionsKpssType(folded, 93) || folded.contains("onlisans")) {
            return profile.getKpssOnlisans();
        }
        if (mentionsKpssType(folded, 94) || folded.contains("ortaogretim")) {
            return profile.getKpssOrtaogretim();
        }
        Double lisans = bestMentionedLisansScore(profile, folded);
        if (lisans != null) {
            return lisans;
        }
        if (profile.getKpssP3() != null) {
            return profile.getKpssP3();
        }
        if (profile.getEducationLevel() == Enums.EducationLevel.ONLISANS) {
            return profile.getKpssOnlisans();
        }
        if (profile.getEducationLevel() == Enums.EducationLevel.LISE) {
            return profile.getKpssOrtaogretim();
        }
        return firstNonNull(profile.getKpssP3(), profile.getKpssP1(), profile.getKpssP2(),
                profile.getKpssOnlisans(), profile.getKpssOrtaogretim());
    }

    private Double bestMentionedLisansScore(Profile profile, String folded) {
        Double best = null;
        if (mentionsKpssType(folded, 1)) {
            best = maxScore(best, profile.getKpssP1());
        }
        if (mentionsKpssType(folded, 2)) {
            best = maxScore(best, profile.getKpssP2());
        }
        if (mentionsKpssType(folded, 3)) {
            best = maxScore(best, profile.getKpssP3());
        }
        return best;
    }

    private boolean mentionsKpssType(String folded, int type) {
        Matcher matcher = KPSS_TYPE.matcher(folded);
        while (matcher.find()) {
            if (clampScore(matcher.group(1)) == type) {
                return true;
            }
        }
        return false;
    }

    private Double maxScore(Double left, Double right) {
        if (left == null) {
            return right;
        }
        if (right == null) {
            return left;
        }
        return Math.max(left, right);
    }

    private Double firstNonNull(Double... values) {
        for (Double value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private boolean blockedByAge(Profile profile, String folded) {
        int age = TextKit.age(profile.getBirthDate(), LocalDate.now(TurkishDates.ISTANBUL));
        if (age < 0) {
            return false;
        }
        Matcher under = AGE_UNDER.matcher(folded);
        if (under.find() && age >= Integer.parseInt(under.group(1))) {
            return true;
        }
        Matcher from = AGE_FROM.matcher(folded);
        if (from.find() && age < Integer.parseInt(from.group(1))) {
            return true;
        }
        Matcher range = AGE_RANGE.matcher(folded);
        if (range.find()) {
            int low = Integer.parseInt(range.group(1));
            int high = Integer.parseInt(range.group(2));
            return age < low || age > high;
        }
        return false;
    }

    private boolean addAge(List<Reason> reasons, Profile profile, String folded) {
        int age = TextKit.age(profile.getBirthDate(), LocalDate.now(TurkishDates.ISTANBUL));
        if (age < 0) {
            return false;
        }
        if (AGE_UNDER.matcher(folded).find() || AGE_FROM.matcher(folded).find() || AGE_RANGE.matcher(folded).find()) {
            reasons.add(new Reason("YAS", "Yaş", "Yaşın " + age + " ve ilandaki yaş aralığının içinde."));
            return true;
        }
        return false;
    }

    private boolean blockedByEducation(Profile profile, String folded) {
        Integer minimum = minimumEducation(folded);
        if (minimum == null || profile.getEducationLevel() == null) {
            return false;
        }
        return profile.getEducationLevel().ordinal() < minimum;
    }

    private boolean addEducation(List<Reason> reasons, Profile profile, String folded) {
        Integer minimum = minimumEducation(folded);
        if (minimum == null || profile.getEducationLevel() == null) {
            return false;
        }
        if (profile.getEducationLevel().ordinal() >= minimum) {
            reasons.add(new Reason("EGITIM", "Öğrenim",
                    educationLabel(profile.getEducationLevel()) + " düzeyin ilanın öğrenim şartını karşılıyor."));
            return true;
        }
        return false;
    }

    private Integer minimumEducation(String folded) {
        int found = -1;
        int index = indexOfLevel(folded, "doktora");
        if (index >= 0) {
            found = Enums.EducationLevel.DOKTORA.ordinal();
        }
        if (folded.contains("yuksek lisans") || folded.contains("yukseklisans")) {
            found = Math.max(found, Enums.EducationLevel.YUKSEK_LISANS.ordinal());
        }
        if (TextKit.containsTerm(folded, "lisans") && !folded.contains("onlisans") && !folded.contains("on lisans")) {
            found = Math.max(found, Enums.EducationLevel.LISANS.ordinal());
        }
        if (folded.contains("onlisans") || folded.contains("on lisans")) {
            if (found < 0) {
                found = Enums.EducationLevel.ONLISANS.ordinal();
            }
        }
        if (found < 0 && (TextKit.containsTerm(folded, "lise") || folded.contains("ortaogretim"))) {
            found = Enums.EducationLevel.LISE.ordinal();
        }
        if (found < 0) {
            return null;
        }
        boolean stated = folded.contains("mezun") || folded.contains("en az");
        return stated ? found : null;
    }

    private int indexOfLevel(String folded, String token) {
        return folded.indexOf(token);
    }

    private boolean blockedByExperience(Profile profile, String folded) {
        Integer years = profile.getExperienceYears();
        Matcher matcher = MIN_YEARS.matcher(folded);
        if (years == null || !matcher.find()) {
            return false;
        }
        return years < Integer.parseInt(matcher.group(1));
    }

    private boolean addExperience(List<Reason> reasons, Profile profile, String folded) {
        Integer years = profile.getExperienceYears();
        Matcher matcher = MIN_YEARS.matcher(folded);
        if (years == null || !matcher.find()) {
            return false;
        }
        int required = Integer.parseInt(matcher.group(1));
        if (years >= required) {
            reasons.add(new Reason("DENEYIM", "Deneyim",
                    "İlan en az " + required + " yıl istiyor, deneyimin " + years + " yıl."));
            return true;
        }
        return false;
    }

    private boolean addCity(List<Reason> reasons, Profile profile, FetchedJob job) {
        List<String> preferred = new ArrayList<>();
        if (profile.getPreferredCities() != null) {
            preferred.addAll(profile.getPreferredCities());
        }
        if (profile.getCity() != null && !profile.getCity().isBlank()) {
            preferred.add(profile.getCity());
        }
        String hit = Cities.findMentioned(job.haystack(), preferred);
        if (hit == null && job.city() != null) {
            hit = Cities.findMentioned(job.city(), preferred);
        }
        if (hit == null) {
            return false;
        }
        reasons.add(new Reason("SEHIR", "Şehir", "Çalışma yeri «" + hit + "» tercihlerinle örtüşüyor."));
        return true;
    }

    private String educationLabel(Enums.EducationLevel level) {
        if (level == null) {
            return "Öğrenim";
        }
        return switch (level) {
            case LISE -> "Lise";
            case ONLISANS -> "Önlisans";
            case LISANS -> "Lisans";
            case YUKSEK_LISANS -> "Yüksek lisans";
            case DOKTORA -> "Doktora";
        };
    }
}
