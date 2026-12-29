package com.isininis.merkezi;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.match.Reason;
import com.isininis.text.TextKit;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
public class MerkeziMatcher {
    public String levelOf(Profile profile) {
        Enums.EducationLevel education = profile == null ? null : profile.getEducationLevel();
        if (education == Enums.EducationLevel.LISE) {
            return "LISE";
        }
        if (education == Enums.EducationLevel.ONLISANS) {
            return "ONLISANS";
        }
        return "LISANS";
    }

    public String kpssLabel(String level) {
        return switch (level) {
            case "LISE" -> "KPSSP94";
            case "ONLISANS" -> "KPSSP93";
            default -> "KPSSP3";
        };
    }

    public Double kpssScore(Profile profile, String level) {
        if (profile == null) {
            return null;
        }
        return switch (level) {
            case "LISE" -> profile.getKpssOrtaogretim();
            case "ONLISANS" -> profile.getKpssOnlisans();
            default -> profile.getKpssP3();
        };
    }

    public boolean profileReady(Profile profile) {
        if (profile == null) {
            return false;
        }
        return hasItems(profile.getOsymNitelikCodes())
                || notBlank(profile.getDepartment())
                || hasItems(profile.getOccupations());
    }

    public boolean usesNitelik(Profile profile) {
        return profile != null && hasItems(profile.getOsymNitelikCodes());
    }

    public Decision evaluate(Profile profile, MerkeziCatalog.Cadre cadre, MerkeziCatalog.Catalog catalog) {
        String level = levelOf(profile);
        if (cadre.level() == null || !cadre.level().equals(level)) {
            return Decision.none();
        }
        String nitelikText = nitelikText(cadre, catalog);
        boolean selected = usesNitelik(profile);
        boolean nitelikHit = selected && nitelikHit(profile.getOsymNitelikCodes(), cadre.nitelik());
        String hay = (cadre.title() == null ? "" : cadre.title()) + "\n" + nitelikText;
        boolean department = !selected && departmentHit(profile.getDepartment(), hay, cadre.title(), catalog, cadre);
        boolean occupation = !selected && occupationHit(profile.getOccupations(), cadre.title());
        if (selected) {
            if (!nitelikHit) {
                return Decision.none();
            }
        } else if (!department && !occupation) {
            return Decision.none();
        }
        List<Reason> reasons = new ArrayList<>();
        reasons.add(new Reason("EGITIM", "Öğrenim", educationLabel(level) + " kadrosu, öğrenim düzeyinle aynı tabloda."));
        if (nitelikHit) {
            reasons.add(new Reason("NITELIK", "Nitelik",
                    "Seçtiğin ÖSYM nitelik kodu bu kadroda aranıyor: " + String.join(", ", cadre.nitelik()) + "."));
        }
        if (department) {
            reasons.add(new Reason("BOLUM", "Bölüm",
                    "«" + profile.getDepartment().trim() + "» bölümün kılavuzdaki nitelik şartıyla örtüşüyor."));
        }
        if (occupation) {
            reasons.add(new Reason("MESLEK", "Meslek",
                    "Unvan, profilindeki meslek ile örtüşüyor."));
        }
        if (cadre.city() != null && !cadre.city().isBlank()) {
            reasons.add(new Reason("SEHIR", "Şehir", cadre.city()));
        }
        Double score = kpssScore(profile, level);
        boolean kontrol = false;
        if (score == null) {
            kontrol = true;
            reasons.add(new Reason("KONTROL", "Kontrol gerekli",
                    kpssLabel(level) + " puanın profilde yok. Tercih için bu puan gerekir."));
        } else {
            reasons.add(new Reason("KPSS", "KPSS",
                    kpssLabel(level) + " puanın " + trimScore(score) + ". Yerleştirme bu puanla yapılır."));
        }
        if (!selected && !department && occupation && notBlank(profile.getDepartment())) {
            kontrol = true;
            reasons.add(new Reason("KONTROL", "Kontrol gerekli",
                    "Unvan uyuyor; kılavuzdaki bölüm şartını kendi diplomanla kontrol et."));
        }
        String foldedNitelik = TextKit.fold(nitelikText);
        if (foldedNitelik.contains("yuksek lisans")
                && profile.getEducationLevel() != Enums.EducationLevel.YUKSEK_LISANS
                && profile.getEducationLevel() != Enums.EducationLevel.DOKTORA) {
            kontrol = true;
            reasons.add(new Reason("KONTROL", "Kontrol gerekli",
                    "Bu kadroda yüksek lisans şartı var. Diplomanı kılavuzdaki öğrenim koşuluyla karşılaştır."));
        }
        String note = cadre.note() == null ? "" : cadre.note();
        String foldedNote = TextKit.fold(note);
        if (foldedNote.contains("ehliyet") || foldedNote.contains("surucu") || foldedNote.contains("sertifika")
                || foldedNote.contains("ambulans")) {
            kontrol = true;
            reasons.add(new Reason("KONTROL", "Kontrol gerekli",
                    "Kadroda ehliyet, sertifika veya ek görev şartı var. Kılavuzdaki açıklamayı oku."));
        }
        int points = 40;
        if (nitelikHit) {
            points += 36;
        }
        if (department) {
            points += 32;
        }
        if (occupation) {
            points += 20;
        }
        if (score != null) {
            points += 8;
        }
        return new Decision(true, Math.min(100, points), kontrol ? "KONTROL" : "UYGUN", reasons, nitelikText);
    }

    private boolean nitelikHit(List<String> selected, List<String> cadreCodes) {
        if (selected == null || cadreCodes == null) {
            return false;
        }
        Set<String> want = new LinkedHashSet<>();
        for (String code : selected) {
            if (notBlank(code)) {
                want.add(code.trim());
            }
        }
        for (String code : cadreCodes) {
            if (code != null && want.contains(code.trim())) {
                return true;
            }
        }
        return false;
    }

    private String nitelikText(MerkeziCatalog.Cadre cadre, MerkeziCatalog.Catalog catalog) {
        StringBuilder out = new StringBuilder();
        if (cadre.nitelik() == null) {
            return "";
        }
        for (String code : cadre.nitelik()) {
            MerkeziCatalog.Nitelik item = catalog.nitelik().get(code);
            if (item != null) {
                out.append(item.text()).append('\n');
            } else {
                out.append(code).append('\n');
            }
        }
        return out.toString();
    }

    private boolean departmentHit(String department, String hay, String title,
                                  MerkeziCatalog.Catalog catalog, MerkeziCatalog.Cadre cadre) {
        if (!notBlank(department)) {
            return false;
        }
        if (TextKit.containsTerm(hay, department) || TextKit.containsTerm(title, department)) {
            return true;
        }
        if (programHit(department, catalog, cadre)) {
            return true;
        }
        String folded = TextKit.fold(department);
        if (folded.contains("hemsire") && TextKit.fold(hay + " " + title).contains("hemsire")) {
            return true;
        }
        if ((folded.contains("ebe") || folded.contains("ebelik")) && TextKit.fold(title).contains("ebe")) {
            return true;
        }
        for (String word : department.split("[^\\p{L}]+")) {
            String token = TextKit.fold(word);
            if (token.length() < 6 || generic(token)) {
                continue;
            }
            if (TextKit.containsTerm(hay, word)) {
                return true;
            }
        }
        return false;
    }

    private boolean programHit(String department, MerkeziCatalog.Catalog catalog, MerkeziCatalog.Cadre cadre) {
        if (cadre.nitelik() == null) {
            return false;
        }
        String foldedDepartment = TextKit.fold(department);
        for (String code : cadre.nitelik()) {
            MerkeziCatalog.Nitelik item = catalog.nitelik().get(code);
            if (item == null || item.programs() == null) {
                continue;
            }
            for (String program : item.programs()) {
                String foldedProgram = TextKit.fold(program);
                if (foldedProgram.contains(foldedDepartment) || foldedDepartment.contains(foldedProgram)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean occupationHit(List<String> occupations, String title) {
        if (occupations == null || title == null) {
            return false;
        }
        String foldedTitle = TextKit.fold(title);
        for (String occupation : occupations) {
            if (!notBlank(occupation)) {
                continue;
            }
            if (TextKit.containsTerm(title, occupation) || foldedTitle.contains(TextKit.fold(occupation))) {
                return true;
            }
            String folded = TextKit.fold(occupation);
            if (folded.contains("hemsire") && foldedTitle.contains("hemsire")) {
                return true;
            }
            if ((folded.equals("ebe") || folded.contains("ebelik")) && foldedTitle.contains("ebe")) {
                return true;
            }
        }
        return false;
    }

    private boolean generic(String token) {
        return token.equals("muhendis") || token.equals("muhendislik") || token.equals("muhendisi")
                || token.equals("muhendisligi") || token.equals("muhendisliginden")
                || token.equals("tekniker") || token.equals("teknisyen") || token.equals("lisans")
                || token.equals("onlisans") || token.equals("bolum") || token.equals("program")
                || token.equals("egitim") || token.equals("mezun") || token.equals("mezunu")
                || token.equals("universite") || token.equals("fakulte");
    }

    private String educationLabel(String level) {
        return switch (level) {
            case "LISE" -> "Ortaöğretim";
            case "ONLISANS" -> "Ön lisans";
            default -> "Lisans";
        };
    }

    private String trimScore(Double score) {
        if (score == Math.rint(score)) {
            return String.valueOf(score.intValue());
        }
        return String.format(Locale.US, "%.2f", score);
    }

    private static boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }

    private static boolean hasItems(List<String> values) {
        return values != null && values.stream().anyMatch(MerkeziMatcher::notBlank);
    }

    public record Decision(
            boolean listed,
            int score,
            String verdict,
            List<Reason> reasons,
            String nitelikText
    ) {
        static Decision none() {
            return new Decision(false, 0, null, List.of(), "");
        }
    }
}
