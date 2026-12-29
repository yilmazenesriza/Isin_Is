package com.isininis.merkezi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.isininis.text.Cities;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class MerkeziCatalog {
    private static final Logger log = LoggerFactory.getLogger(MerkeziCatalog.class);

    private final ObjectMapper mapper;
    private Catalog catalog = Catalog.empty();
    private List<MasterNitelik> masterNitelikler = List.of();

    public MerkeziCatalog(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @PostConstruct
    public void load() {
        loadMasterNitelikler();
        try (InputStream in = new ClassPathResource("merkezi/kpss-2026-3.json").getInputStream()) {
            CatalogFile file = mapper.readValue(in, CatalogFile.class);
            Map<String, Nitelik> nitelik = new LinkedHashMap<>();
            if (file.nitelik() != null) {
                for (Nitelik item : file.nitelik()) {
                    if (item != null && item.code() != null) {
                        nitelik.put(item.code(), item);
                    }
                }
            }
            List<Cadre> cadres = new ArrayList<>();
            if (file.cadres() != null) {
                for (Cadre row : file.cadres()) {
                    if (row == null || row.code() == null || row.title() == null) {
                        continue;
                    }
                    cadres.add(row.withCity(Cities.normalize(row.city())));
                }
            }
            catalog = new Catalog(
                    file.code(),
                    file.title(),
                    file.organization(),
                    file.preferenceStart(),
                    file.preferenceEnd(),
                    file.preferenceStartLabel(),
                    file.preferenceEndLabel(),
                    file.feeLabel(),
                    file.maxPreferences(),
                    file.guideUrl(),
                    file.applyUrl(),
                    file.announcementUrl(),
                    file.cadreCount(),
                    file.quotaTotal(),
                    List.copyOf(cadres),
                    Map.copyOf(nitelik)
            );
            log.info("Merkezi atama kataloğu yüklendi. {} kadro, {} kontenjan.", cadres.size(), file.quotaTotal());
        } catch (Exception ex) {
            log.warn("Merkezi atama kataloğu okunamadı: {}", ex.getMessage());
            catalog = Catalog.empty();
        }
    }

    public Catalog current() {
        return catalog;
    }

    public List<MasterNitelik> masterNitelikler() {
        return masterNitelikler;
    }

    private void loadMasterNitelikler() {
        try (InputStream in = new ClassPathResource("merkezi/osym-nitelikler.json").getInputStream()) {
            MasterNitelik[] rows = mapper.readValue(in, MasterNitelik[].class);
            Map<String, MasterNitelik> unique = new LinkedHashMap<>();
            if (rows != null) {
                for (MasterNitelik item : rows) {
                    if (item == null || item.code() == null || item.code().isBlank()) {
                        continue;
                    }
                    unique.putIfAbsent(item.code(), item.normalized());
                }
            }
            masterNitelikler = List.copyOf(unique.values());
            log.info("ÖSYM nitelik kataloğu yüklendi. {} kod.", masterNitelikler.size());
        } catch (Exception ex) {
            log.warn("ÖSYM nitelik kataloğu okunamadı: {}", ex.getMessage());
            masterNitelikler = List.of();
        }
    }

    public record CatalogFile(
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
            List<Cadre> cadres,
            List<Nitelik> nitelik
    ) {}

    public record Catalog(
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
            List<Cadre> cadres,
            Map<String, Nitelik> nitelik
    ) {
        static Catalog empty() {
            return new Catalog("", "", "", "", "", "", "", "", 30, "", "", "", 0, 0, List.of(), Map.of());
        }

        public boolean ready() {
            return cadres != null && !cadres.isEmpty();
        }
    }

    public record Cadre(
            String code,
            String sbCode,
            String organization,
            String title,
            String city,
            String teskilat,
            int quota,
            List<String> nitelik,
            String note,
            String level
    ) {
        Cadre withCity(String normalized) {
            return new Cadre(code, sbCode, organization, title, normalized == null ? city : normalized,
                    teskilat, quota, nitelik == null ? List.of() : nitelik, note == null ? "" : note, level);
        }
    }

    public record MasterNitelik(String code, String condition, List<String> programs, List<String> levels) {
        MasterNitelik normalized() {
            return new MasterNitelik(
                    code,
                    condition == null ? "" : condition,
                    programs == null ? List.of() : List.copyOf(programs),
                    levels == null ? List.of() : List.copyOf(levels)
            );
        }
    }

    public record Nitelik(String code, String condition, List<String> programs) {
        public String text() {
            StringBuilder out = new StringBuilder();
            if (condition != null) {
                out.append(condition);
            }
            if (programs != null) {
                for (String program : programs) {
                    out.append(' ').append(program);
                }
            }
            return out.toString();
        }
    }
}
