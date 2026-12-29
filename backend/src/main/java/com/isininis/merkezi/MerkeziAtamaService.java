package com.isininis.merkezi;

import com.isininis.domain.Profile;
import com.isininis.match.Reason;
import com.isininis.profile.ProfileService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MerkeziAtamaService {
    private final MerkeziCatalog catalog;
    private final MerkeziMatcher matcher;
    private final ProfileService profiles;
    private final MerkeziGuideWatch watch;

    public MerkeziAtamaService(MerkeziCatalog catalog, MerkeziMatcher matcher, ProfileService profiles,
                               MerkeziGuideWatch watch) {
        this.catalog = catalog;
        this.matcher = matcher;
        this.profiles = profiles;
        this.watch = watch;
    }

    public MerkeziResponse current() {
        MerkeziCatalog.Catalog data = catalog.current();
        Profile profile = profiles.current();
        String level = matcher.levelOf(profile);
        List<CadreMatch> matches = new ArrayList<>();
        int uygun = 0;
        int kontrol = 0;
        if (data.ready() && matcher.profileReady(profile)) {
            for (MerkeziCatalog.Cadre cadre : data.cadres()) {
                MerkeziMatcher.Decision decision = matcher.evaluate(profile, cadre, data);
                if (!decision.listed()) {
                    continue;
                }
                if ("KONTROL".equals(decision.verdict())) {
                    kontrol++;
                } else {
                    uygun++;
                }
                matches.add(new CadreMatch(
                        cadre.code(),
                        cadre.title(),
                        cadre.organization(),
                        cadre.city(),
                        cadre.quota(),
                        cadre.teskilat(),
                        "Sözleşmeli (4/B)",
                        matcher.kpssLabel(level),
                        cadre.nitelik(),
                        decision.nitelikText(),
                        cadre.note(),
                        decision.verdict(),
                        decision.score(),
                        decision.reasons()
                ));
            }
            matches.sort(Comparator
                    .comparing((CadreMatch item) -> item.city() == null ? "" : item.city())
                    .thenComparing(CadreMatch::title)
                    .thenComparing(CadreMatch::code));
        }
        String message;
        if (!data.ready()) {
            message = "Merkezi atama kadroları henüz yüklenmedi.";
        } else if (!matcher.profileReady(profile)) {
            message = "Kadroları görmek için profiline ÖSYM nitelik kodu, bölüm veya meslek yaz.";
        } else if (matches.isEmpty()) {
            message = matcher.usesNitelik(profile)
                    ? "Seçtiğin nitelik kodlarına uyan kadro yok. Kodu ve öğrenim düzeyini kontrol et."
                    : "Profiline uyan merkezi atama kadrosu yok. Bölüm veya nitelik kodunu kontrol et.";
        } else if (matcher.usesNitelik(profile)) {
            message = "Kadrolar seçtiğin ÖSYM nitelik kodlarına göre süzüldü. Tercihten önce kılavuzu ve özel şartları oku.";
        } else {
            message = "Nitelik kodu seçilmediği için kadrolar bölüm/programa göre süzüldü. Tercihten önce kılavuzu oku.";
        }
        MerkeziGuideWatch.Pending pending = watch.pending();
        return new MerkeziResponse(
                data.ready(),
                data.code(),
                data.title(),
                data.organization(),
                data.preferenceStart(),
                data.preferenceEnd(),
                data.preferenceStartLabel(),
                data.preferenceEndLabel(),
                data.feeLabel(),
                data.maxPreferences(),
                data.guideUrl(),
                data.applyUrl(),
                data.announcementUrl(),
                data.cadreCount(),
                data.quotaTotal(),
                matcher.profileReady(profile),
                matcher.usesNitelik(profile),
                level,
                matcher.kpssLabel(level),
                uygun,
                kontrol,
                matches.size(),
                message,
                pending.title(),
                pending.url(),
                matches
        );
    }

    public List<NitelikOption> nitelikler() {
        List<MerkeziCatalog.MasterNitelik> master = catalog.masterNitelikler();
        if (master != null && !master.isEmpty()) {
            List<NitelikOption> out = new ArrayList<>();
            for (MerkeziCatalog.MasterNitelik item : master) {
                out.add(new NitelikOption(
                        item.code(),
                        item.condition() == null ? "" : item.condition(),
                        item.programs() == null ? List.of() : item.programs(),
                        item.levels() == null ? List.of() : item.levels()
                ));
            }
            out.sort(Comparator.comparing(NitelikOption::code));
            return out;
        }
        MerkeziCatalog.Catalog data = catalog.current();
        Map<String, Set<String>> levels = new LinkedHashMap<>();
        for (MerkeziCatalog.Cadre cadre : data.cadres()) {
            if (cadre.nitelik() == null) {
                continue;
            }
            for (String code : cadre.nitelik()) {
                levels.computeIfAbsent(code, key -> new LinkedHashSet<>()).add(cadre.level());
            }
        }
        List<NitelikOption> out = new ArrayList<>();
        for (MerkeziCatalog.Nitelik item : data.nitelik().values()) {
            Set<String> itemLevels = levels.getOrDefault(item.code(), Set.of());
            out.add(new NitelikOption(
                    item.code(),
                    item.condition() == null ? "" : item.condition(),
                    item.programs() == null ? List.of() : item.programs(),
                    List.copyOf(itemLevels)
            ));
        }
        out.sort(Comparator.comparing(NitelikOption::code));
        return out;
    }

    public record MerkeziResponse(
            boolean catalogReady,
            String code,
            String title,
            String organization,
            String preferenceStart,
            String preferenceEnd,
            String preferenceStartLabel,
            String preferenceEndLabel,
            String feeLabel,
            int maxPreferences,
            String guideUrl,
            String applyUrl,
            String announcementUrl,
            int cadreCount,
            int quotaTotal,
            boolean profileReady,
            boolean nitelikSelected,
            String level,
            String kpssType,
            int uygunCount,
            int kontrolCount,
            int matchedCount,
            String message,
            String pendingGuideTitle,
            String pendingGuideUrl,
            List<CadreMatch> cadres
    ) {}

    public record CadreMatch(
            String code,
            String title,
            String organization,
            String city,
            int quota,
            String teskilat,
            String employment,
            String kpssType,
            List<String> nitelik,
            String nitelikText,
            String note,
            String verdict,
            int score,
            List<Reason> reasons
    ) {}

    public record NitelikOption(
            String code,
            String condition,
            List<String> programs,
            List<String> levels
    ) {}
}
