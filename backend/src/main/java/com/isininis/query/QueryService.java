package com.isininis.query;

import com.isininis.auth.CurrentUser;
import com.isininis.domain.Enums;
import com.isininis.domain.Profile;
import com.isininis.domain.QueryRun;
import com.isininis.domain.SourceReport;
import com.isininis.profile.ProfileService;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.QueryRunRepository;
import com.isininis.source.FetchedJob;
import com.isininis.source.ListingSource;
import com.isininis.source.SourceBatch;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Service
public class QueryService {
    private final ProfileService profiles;
    private final QueryRunRepository runs;
    private final JobMatchRepository matches;
    private final MatchStore store;
    private final QuerySettingsService settings;
    private final CurrentUser currentUser;
    private final List<ListingSource> sources;
    private final ConcurrentHashMap<Long, Boolean> runningProfiles = new ConcurrentHashMap<>();
    private final Semaphore slots = new Semaphore(2);

    public QueryService(ProfileService profiles, QueryRunRepository runs, JobMatchRepository matches,
                        MatchStore store, QuerySettingsService settings, CurrentUser currentUser,
                        List<ListingSource> sources) {
        this.profiles = profiles;
        this.runs = runs;
        this.matches = matches;
        this.store = store;
        this.settings = settings;
        this.currentUser = currentUser;
        this.sources = sources;
    }

    public QueryRun execute() {
        Profile profile = profiles.requireReady();
        settings.assertAllowed(currentUser.require(), profile.getId());
        if (runningProfiles.putIfAbsent(profile.getId(), Boolean.TRUE) != null) {
            throw new IllegalArgumentException("Bu profil için tarama zaten sürüyor.");
        }
        if (!slots.tryAcquire()) {
            runningProfiles.remove(profile.getId());
            throw new IllegalArgumentException("Şu anda başka taramalar sürüyor. Biraz sonra yeniden dene.");
        }
        QueryRun run = new QueryRun();
        run.setProfileId(profile.getId());
        ExecutorService pool = null;
        try {
            run = runs.save(run);
            pool = Executors.newFixedThreadPool(Math.max(1, sources.size()));
            List<ListingSource> active = new ArrayList<>();
            List<Future<SourceBatch>> futures = new ArrayList<>();
            List<SourceReport> reports = new ArrayList<>();
            for (ListingSource source : sources) {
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
                    batch = futures.get(i).get(50, TimeUnit.SECONDS);
                } catch (Exception ex) {
                    batch = SourceBatch.failed(source.kind().name() + " yanıtı zaman aşımına uğradı.");
                }
                batches.put(source.kind(), batch);
                jobs.addAll(batch.jobs());
            }
            MatchStore.SaveResult saved = store.save(profile.getId(), run, jobs);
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
                        batch.message()
                ));
            }
            run.setSources(new ArrayList<>(reports));
            run.setNewMatchCount(saved.freshCount());
            run.setTotalMatchCount((int) matches.countOpenByProfileId(profile.getId(), Deadlines.today()));
            run.setStatus(Enums.QueryStatus.DONE);
            run.setFinishedAt(Instant.now());
            return runs.save(run);
        } catch (RuntimeException ex) {
            if (run.getId() != null) {
                run.setStatus(Enums.QueryStatus.FAILED);
                run.setFinishedAt(Instant.now());
                runs.save(run);
            }
            throw ex;
        } finally {
            if (pool != null) {
                pool.shutdownNow();
            }
            slots.release();
            runningProfiles.remove(profile.getId());
        }
    }

    public QueryRun latest() {
        Profile profile = profiles.current();
        if (profile.getId() == null) {
            return null;
        }
        return runs.findTopByProfileIdOrderByIdDesc(profile.getId()).orElse(null);
    }
}
