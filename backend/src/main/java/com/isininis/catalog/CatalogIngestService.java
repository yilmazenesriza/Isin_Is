package com.isininis.catalog;

import com.isininis.domain.Enums;
import com.isininis.domain.JobPosting;
import com.isininis.domain.Profile;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.JobPostingRepository;
import com.isininis.source.FetchedJob;
import com.isininis.source.KariyerKapisiSource;
import com.isininis.source.ListingSource;
import com.isininis.source.ResmiGazeteSource;
import com.isininis.source.SourceBatch;
import com.isininis.text.Cities;
import com.isininis.text.TextKit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Service
public class CatalogIngestService {
    private static final Logger log = LoggerFactory.getLogger(CatalogIngestService.class);

    private final List<ListingSource> sources;
    private final JobPostingRepository postings;
    private final JobMatchRepository matches;
    private volatile boolean running;

    public CatalogIngestService(List<ListingSource> sources, JobPostingRepository postings, JobMatchRepository matches) {
        this.sources = sources;
        this.postings = postings;
        this.matches = matches;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void repairKariyerKapisiUrls() {
        int repaired = 0;
        for (JobPosting posting : postings.findBySource(Enums.JobSource.KARIYER_KAPISI)) {
            String guid = posting.getExternalId();
            if (guid == null || guid.isBlank() || guid.indexOf('#') >= 0) {
                continue;
            }
            String detail = KariyerKapisiSource.announcementUrl(guid);
            if (detail.isBlank() || detail.equals(posting.getUrl())) {
                continue;
            }
            posting.setUrl(detail);
            postings.save(posting);
            repaired++;
        }
        if (repaired > 0) {
            log.info("Kariyer Kapısı kaynak bağlantısı {} ilanda düzeltildi.", repaired);
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void dropNonPersonnelResmiGazete() {
        int dropped = 0;
        for (JobPosting posting : postings.findBySource(Enums.JobSource.RESMI_GAZETE)) {
            String title = posting.getTitle();
            String summary = posting.getSummary();
            String folded = TextKit.fold((title == null ? "" : title) + "\n" + (summary == null ? "" : summary));
            boolean banned = folded.contains("yasaklama") || folded.contains("ihalelere katilmak");
            boolean unread = summary == null || title == null || summary.trim().equals(title.trim())
                    || summary.trim().length() <= title.trim().length() + 8;
            if (!banned && (unread || ResmiGazeteSource.personnelNotice(title, summary))) {
                continue;
            }
            matches.deleteAll(matches.findByJobId(posting.getId()));
            postings.delete(posting);
            dropped++;
        }
        if (dropped > 0) {
            matches.flush();
            postings.flush();
            log.info("Resmî Gazete personel dışı {} duyuru silindi.", dropped);
        }
    }

    @Scheduled(fixedDelayString = "${isinis.catalog.delay-ms:3600000}", initialDelayString = "${isinis.catalog.initial-delay-ms:120000}")
    public void hourly() {
        if (running) {
            return;
        }
        running = true;
        try {
            Profile probe = catalogProfile();
            List<ListingSource> active = sources.stream()
                    .filter(ListingSource::catalogCapable)
                    .filter(source -> source.enabledFor(Enums.Target.KAMU))
                    .toList();
            ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, active.size()));
            try {
                List<Future<SourceBatch>> futures = new ArrayList<>();
                for (ListingSource source : active) {
                    futures.add(pool.submit(() -> source.fetch(probe)));
                }
                List<FetchedJob> jobs = new ArrayList<>();
                for (int i = 0; i < futures.size(); i++) {
                    ListingSource source = active.get(i);
                    try {
                        SourceBatch batch = futures.get(i).get(120, TimeUnit.SECONDS);
                        jobs.addAll(batch.jobs());
                        log.info("Katalog {} → {} ilan ({})", source.kind(), batch.fetched(), batch.message());
                    } catch (Exception ex) {
                        log.warn("Katalog {} başarısız: {}", source.kind(), ex.toString());
                    }
                }
                int saved = upsertAll(jobs);
                log.info("Katalog taraması bitti. {} ilan yazıldı/güncellendi.", saved);
            } finally {
                pool.shutdownNow();
            }
        } finally {
            running = false;
        }
    }

    @Transactional
    public int upsertAll(List<FetchedJob> jobs) {
        Instant now = Instant.now();
        int count = 0;
        for (FetchedJob fetched : jobs) {
            if (fetched.externalId() == null || TextKit.clip(fetched.externalId(), 180).isBlank()
                    || fetched.title() == null || TextKit.clip(fetched.title(), 300).isBlank()) {
                continue;
            }
            JobPosting posting = postings.findBySourceAndExternalId(fetched.source(), fetched.externalId())
                    .orElseGet(JobPosting::new);
            boolean fresh = posting.getId() == null;
            posting.setSource(fetched.source());
            posting.setExternalId(TextKit.clip(fetched.externalId(), 180));
            posting.setTitle(TextKit.clip(fetched.title(), 300));
            posting.setOrganization(TextKit.clip(fetched.organization(), 200));
            posting.setCity(Cities.normalize(TextKit.stored(fetched.city())));
            posting.setUrl(TextKit.clip(fetched.url(), 1000));
            posting.setPublishedAt(fetched.publishedAt());
            posting.setDeadline(fetched.deadline());
            if (fetched.summary() != null && !fetched.summary().isBlank()) {
                posting.setSummary(TextKit.clip(fetched.summary(), 7000));
            }
            posting.setSector(fetched.sector());
            posting.setMunicipality(fetched.municipality());
            posting.setLastSeenAt(now);
            if (fresh) {
                posting.setFirstSeenAt(now);
            }
            postings.save(posting);
            count++;
        }
        return count;
    }

    private Profile catalogProfile() {
        Profile profile = new Profile();
        profile.setTarget(Enums.Target.KAMU);
        profile.setEducationLevel(Enums.EducationLevel.LISANS);
        profile.setDepartment("");
        profile.setPreferredCities(List.of());
        profile.setSkills(List.of());
        profile.setProgrammingLanguages(List.of());
        profile.setKeywords(List.of());
        return profile;
    }
}
