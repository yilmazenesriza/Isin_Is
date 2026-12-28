package com.isininis.query;

import com.isininis.auth.CurrentUser;
import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.domain.QueryRun;
import com.isininis.domain.SourceReport;
import com.isininis.profile.ProfileService;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.ProfileRepository;
import com.isininis.repo.QueryRunRepository;
import com.isininis.source.FetchedJob;
import com.isininis.source.ListingSource;
import com.isininis.source.SourceBatch;
import com.isininis.text.TextKit;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Service
public class QueryService {
    private static final Duration STALE_AFTER = Duration.ofMinutes(4);

    private final ProfileService profiles;
    private final ProfileRepository profileRows;
    private final QueryRunRepository runs;
    private final JobMatchRepository matches;
    private final MatchStore store;
    private final QuerySettingsService settings;
    private final CurrentUser currentUser;
    private final com.isininis.profile.GuestProfiles guests;
    private final com.isininis.auth.RequestLimiter limiter;
    private final List<ListingSource> sources;
    private final ConcurrentHashMap<Long, Boolean> runningProfiles = new ConcurrentHashMap<>();
    private final Semaphore slots = new Semaphore(2);
    private final ExecutorService workers = Executors.newFixedThreadPool(2);

    public QueryService(ProfileService profiles, ProfileRepository profileRows, QueryRunRepository runs,
                        JobMatchRepository matches, MatchStore store, QuerySettingsService settings,
                        CurrentUser currentUser, com.isininis.profile.GuestProfiles guests,
                        com.isininis.auth.RequestLimiter limiter, List<ListingSource> sources) {
        this.profiles = profiles;
        this.profileRows = profileRows;
        this.runs = runs;
        this.matches = matches;
        this.store = store;
        this.settings = settings;
        this.currentUser = currentUser;
        this.guests = guests;
        this.limiter = limiter;
        this.sources = sources;
    }

    /**
     * Background profile query used by the daily digest. Returns null when this
     * profile or the source slots are already busy, so the caller can retry.
     */
    public QueryRun runScheduled(Long profileId) {
        return runScheduled(profileId, null, "", null);
    }

    public QueryRun runScheduled(Long profileId, List<String> requestedSources, String requestedWindow,
                                 List<String> requestedModes) {
        if (profileId == null) {
            return null;
        }
        Profile profile = profileRows.findById(profileId).orElse(null);
        if (profile == null || !profile.readyToQuery()) {
            return null;
        }
        Set<Enums.JobSource> selected = selectedSources(requestedSources);
        String publishedWindow = PublishedWindows.normalize(requestedWindow);
        String workplaceModes = WorkplaceModes.normalize(requestedModes);
        failIfStale(profileId);
        if (runningProfiles.putIfAbsent(profileId, Boolean.TRUE) != null) {
            return null;
        }
        if (!slots.tryAcquire()) {
            runningProfiles.remove(profileId);
            return null;
        }
        QueryRun run = new QueryRun();
        run.setProfileId(profileId);
        run.setStatus(Enums.QueryStatus.RUNNING);
        run.setPublishedWindow(publishedWindow);
        run.setWorkplaceModes(workplaceModes);
        try {
            run = runs.save(run);
        } catch (RuntimeException ex) {
            slots.release();
            runningProfiles.remove(profileId);
            throw ex;
        }
        finish(run.getId(), profileId, selected, publishedWindow, workplaceModes);
        return runs.findById(run.getId()).orElse(run);
    }

    public QueryRun execute(List<String> requestedSources, String requestedWindow, List<String> requestedModes) {
        Set<Enums.JobSource> selected = selectedSources(requestedSources);
        String publishedWindow = PublishedWindows.normalize(requestedWindow);
        String workplaceModes = WorkplaceModes.normalize(requestedModes);
        Profile profile = profiles.requireReady();
        var user = currentUser.optional();
        if (user == null) {
            guests.assertCanQuery(profile);
            var attrs = (org.springframework.web.context.request.ServletRequestAttributes)
                    org.springframework.web.context.request.RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                limiter.check("guest-query-ip", attrs.getRequest(), "", 3, Duration.ofDays(1));
            }
            profile.setUpdatedAt(Instant.now());
            profileRows.save(profile);
        } else {
            settings.assertAllowed(user, profile.getId());
        }
        failIfStale(profile.getId());
        if (runningProfiles.putIfAbsent(profile.getId(), Boolean.TRUE) != null) {
            throw new IllegalArgumentException("Bu profil için tarama zaten sürüyor.");
        }
        if (!slots.tryAcquire()) {
            runningProfiles.remove(profile.getId());
            throw new IllegalArgumentException("Şu anda başka taramalar sürüyor. Biraz sonra yeniden dene.");
        }
        QueryRun run = new QueryRun();
        run.setProfileId(profile.getId());
        run.setStatus(Enums.QueryStatus.RUNNING);
        run.setPublishedWindow(publishedWindow);
        run.setWorkplaceModes(workplaceModes);
        try {
            run = runs.save(run);
        } catch (RuntimeException ex) {
            slots.release();
            runningProfiles.remove(profile.getId());
            throw ex;
        }
        Long runId = run.getId();
        Long profileId = profile.getId();
        workers.submit(() -> finish(runId, profileId, selected, publishedWindow, workplaceModes));
        return run;
    }

    private void finish(Long runId, Long profileId, Set<Enums.JobSource> selected, String publishedWindow, String workplaceModes) {
        ExecutorService pool = null;
        try {
            QueryRun run = runs.findById(runId).orElseThrow();
            Profile profile = profileRows.findById(profileId).orElseThrow();
            pool = Executors.newFixedThreadPool(Math.max(1, sources.size()));
            List<ListingSource> active = new ArrayList<>();
            List<Future<SourceBatch>> futures = new ArrayList<>();
            List<SourceReport> reports = new ArrayList<>();
            for (ListingSource source : sources) {
                if (!selected.contains(source.kind())) {
                    reports.add(new SourceReport(source.kind(), "ATLANDI", 0, 0, "Bu taramada seçilmedi."));
                    continue;
                }
                if (!source.enabledFor(profile.getTarget())) {
                    reports.add(new SourceReport(source.kind(), "ATLANDI", 0, 0, "Seçtiğin hedef bu kaynağı kapsamıyor."));
                    continue;
                }
                active.add(source);
                futures.add(pool.submit(() -> source.fetch(profile)));
            }
            Map<Enums.JobSource, SourceBatch> batches = new HashMap<>();
            List<FetchedJob> jobs = new ArrayList<>();
            for (int i = 0; i < futures.size(); i++) {
                ListingSource source = active.get(i);
                SourceBatch batch;
                try {
                    int waitSeconds = source.kind() == Enums.JobSource.LINKEDIN ? 170 : 120;
                    batch = futures.get(i).get(waitSeconds, TimeUnit.SECONDS);
                } catch (Exception ex) {
                    batch = SourceBatch.failed(source.kind().name() + " yanıtı zaman aşımına uğradı.");
                }
                batches.put(source.kind(), batch);
                jobs.addAll(batch.jobs());
            }
            MatchStore.SaveResult saved = store.save(profile.getId(), run, jobs, publishedWindow, workplaceModes);
            for (ListingSource source : sources) {
                if (reports.stream().anyMatch(report -> report.getSource() == source.kind())) {
                    continue;
                }
                SourceBatch batch = batches.getOrDefault(source.kind(), SourceBatch.failed("Kaynak çalışmadı."));
                int matched = saved.matchedBySource().getOrDefault(source.kind(), 0);
                reports.add(new SourceReport(
                        source.kind(),
                        batch.ok() ? "TAMAM" : "HATA",
                        batch.fetched(),
                        matched,
                        TextKit.clip(batch.message(), 500)
                ));
            }
            run.setSources(new ArrayList<>(reports));
            run.setNewMatchCount(saved.freshCount());
            run.setTotalMatchCount((int) matches.countOpenByProfileId(profile.getId(), Deadlines.today()));
            run.setStatus(Enums.QueryStatus.DONE);
            run.setFinishedAt(Instant.now());
            runs.save(run);
        } catch (RuntimeException ex) {
            runs.findById(runId).ifPresent(run -> {
                run.setStatus(Enums.QueryStatus.FAILED);
                run.setFinishedAt(Instant.now());
                runs.save(run);
            });
        } finally {
            if (pool != null) {
                pool.shutdownNow();
            }
            slots.release();
            runningProfiles.remove(profileId);
        }
    }

    public QueryRun latest() {
        Profile profile = profiles.current();
        if (profile.getId() == null) {
            return null;
        }
        failIfStale(profile.getId());
        return runs.findTopByProfileIdOrderByIdDesc(profile.getId()).orElse(null);
    }

    private void failIfStale(Long profileId) {
        QueryRun latest = runs.findTopByProfileIdOrderByIdDesc(profileId).orElse(null);
        if (latest == null || latest.getStatus() != Enums.QueryStatus.RUNNING || latest.getStartedAt() == null) {
            return;
        }
        if (latest.getStartedAt().plus(STALE_AFTER).isAfter(Instant.now())) {
            return;
        }
        latest.setStatus(Enums.QueryStatus.FAILED);
        latest.setFinishedAt(Instant.now());
        runs.save(latest);
        runningProfiles.remove(profileId);
    }

    private Set<Enums.JobSource> selectedSources(List<String> requested) {
        if (requested == null || requested.isEmpty()) {
            return EnumSet.allOf(Enums.JobSource.class);
        }
        EnumSet<Enums.JobSource> selected = EnumSet.noneOf(Enums.JobSource.class);
        for (String raw : requested) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            try {
                selected.add(Enums.JobSource.valueOf(raw.trim()));
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Kaynak seçimi geçersiz.");
            }
        }
        if (selected.isEmpty()) {
            throw new IllegalArgumentException("En az bir kaynak seç.");
        }
        return selected;
    }

    @PreDestroy
    void stop() {
        workers.shutdownNow();
    }
}
