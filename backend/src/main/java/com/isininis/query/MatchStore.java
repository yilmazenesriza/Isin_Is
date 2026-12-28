package com.isininis.query;

import com.isininis.domain.Enums;
import com.isininis.domain.JobMatch;
import com.isininis.domain.JobPosting;
import com.isininis.domain.MatchReason;
import com.isininis.domain.Profile;
import com.isininis.domain.QueryRun;
import com.isininis.match.CriteriaMatcher;
import com.isininis.match.Decision;
import com.isininis.match.Reason;
import com.isininis.repo.JobMatchRepository;
import com.isininis.repo.JobPostingRepository;
import com.isininis.repo.ProfileRepository;
import com.isininis.source.FetchedJob;
import com.isininis.text.Cities;
import com.isininis.text.TextKit;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class MatchStore {
    private final JobPostingRepository postings;
    private final JobMatchRepository matches;
    private final ProfileRepository profiles;
    private final CriteriaMatcher matcher;

    public MatchStore(JobPostingRepository postings, JobMatchRepository matches, ProfileRepository profiles, CriteriaMatcher matcher) {
        this.postings = postings;
        this.matches = matches;
        this.profiles = profiles;
        this.matcher = matcher;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void dropUnlistedMatches() {
        int dropped = 0;
        for (Profile profile : profiles.findAll()) {
            if (profile.getId() == null) {
                continue;
            }
            for (JobMatch match : matches.findByProfileId(profile.getId())) {
                Decision decision = matcher.evaluate(profile, toFetched(match.getJob()));
                if (!decision.listed()) {
                    matches.delete(match);
                    dropped++;
                    continue;
                }
                match.setScore(decision.score());
                match.setVerdict(decision.verdict() == null ? "UYGUN" : decision.verdict());
                match.getReasons().clear();
                for (Reason reason : decision.reasons()) {
                    match.getReasons().add(new MatchReason(reason.code(), reason.label(), reason.detail()));
                }
            }
        }
        if (dropped > 0) {
            matches.flush();
        }
    }

    @Transactional
    public SaveResult save(Long profileId, QueryRun run, List<FetchedJob> jobs) {
        return save(profileId, run, jobs, run == null ? "" : run.getPublishedWindow(),
                run == null ? "" : run.getWorkplaceModes());
    }

    @Transactional
    public SaveResult save(Long profileId, QueryRun run, List<FetchedJob> jobs, String publishedWindow) {
        return save(profileId, run, jobs, publishedWindow, run == null ? "" : run.getWorkplaceModes());
    }

    @Transactional
    public SaveResult save(Long profileId, QueryRun run, List<FetchedJob> jobs, String publishedWindow, String workplaceModes) {
        Profile profile = profiles.findById(profileId).orElseThrow();
        Map<String, FetchedJob> unique = new LinkedHashMap<>();
        for (FetchedJob job : jobs) {
            if (job.externalId() == null || TextKit.clip(job.externalId(), 180).isBlank()
                    || job.title() == null || TextKit.clip(job.title(), 300).isBlank()) {
                continue;
            }
            unique.putIfAbsent(job.source().name() + ":" + job.externalId(), job);
        }
        List<FetchedJob> listings = collapseDuplicates(new ArrayList<>(unique.values()));
        Instant now = Instant.now();
        Map<String, JobPosting> savedPostings = new LinkedHashMap<>();
        for (FetchedJob fetched : listings) {
            JobPosting posting = upsert(fetched, now);
            savedPostings.put(key(posting), posting);
        }
        for (JobPosting recent : postings.findByLastSeenAtAfter(now.minus(10, ChronoUnit.DAYS))) {
            if (legacyKkPosition(recent.getSource(), recent.getExternalId())) {
                continue;
            }
            savedPostings.putIfAbsent(key(recent), recent);
        }
        purgeLegacyKkPositions();

        matches.deleteAll(matches.findByProfileId(profileId));
        matches.flush();
        Map<Enums.JobSource, Integer> matched = new HashMap<>();
        int freshCount = 0;
        Set<Long> used = new HashSet<>();
        for (JobPosting posting : collapsePostings(new ArrayList<>(savedPostings.values()))) {
            if (legacyKkPosition(posting.getSource(), posting.getExternalId())) {
                continue;
            }
            if (!Deadlines.stillOpen(posting.getDeadline())) {
                continue;
            }
            if (!PublishedWindows.includes(posting.getPublishedAt(), publishedWindow)) {
                continue;
            }
            if (!WorkplaceModes.includes(posting.getTitle(), posting.getCity(), posting.getSummary(), workplaceModes)) {
                continue;
            }
            if (!Cities.allowed(profile.getPreferredCities(), posting.getCity(), postingText(posting))) {
                continue;
            }
            if (!used.add(posting.getId())) {
                continue;
            }
            Decision decision = matcher.evaluate(profile, toFetched(posting));
            if (!decision.listed()) {
                continue;
            }
            JobMatch match = new JobMatch();
            match.setProfile(profile);
            match.setJob(posting);
            match.setScore(decision.score());
            match.setVerdict(decision.verdict() == null ? "UYGUN" : decision.verdict());
            match.setFirstQueryRunId(run.getId());
            match.setLastQueryRunId(run.getId());
            match.setCreatedAt(now);
            match.setLastSeenAt(now);
            for (Reason reason : decision.reasons()) {
                match.getReasons().add(new MatchReason(reason.code(), reason.label(), reason.detail()));
            }
            matches.save(match);
            freshCount++;
            matched.merge(posting.getSource(), 1, Integer::sum);
        }
        return new SaveResult(freshCount, matched);
    }

    private JobPosting upsert(FetchedJob fetched, Instant now) {
        JobPosting posting = postings.findBySourceAndExternalId(fetched.source(), fetched.externalId())
                .orElseGet(JobPosting::new);
        boolean fresh = posting.getId() == null;
        posting.setSource(fetched.source());
        posting.setExternalId(TextKit.clip(fetched.externalId(), 180));
        posting.setTitle(TextKit.clip(fetched.title(), 300));
        posting.setOrganization(TextKit.clip(fetched.organization(), 200));
        posting.setCity(Cities.normalize(TextKit.stored(fetched.city())));
        posting.setUrl(TextKit.clip(fetched.url(), 1000));
        if (fetched.publishedAt() != null || posting.getPublishedAt() == null) {
            posting.setPublishedAt(fetched.publishedAt());
        }
        posting.setDeadline(fetched.deadline());
        // Keep an earlier, richer body when this fetch did not manage to read one.
        if (fetched.summary() != null && !fetched.summary().isBlank()) {
            posting.setSummary(TextKit.clip(fetched.summary(), 7000));
        }
        posting.setSector(fetched.sector());
        posting.setMunicipality(fetched.municipality());
        posting.setLastSeenAt(now);
        if (fresh) {
            posting.setFirstSeenAt(now);
        }
        return postings.save(posting);
    }

    private String postingText(JobPosting posting) {
        return (posting.getTitle() == null ? "" : posting.getTitle()) + "\n"
                + (posting.getOrganization() == null ? "" : posting.getOrganization()) + "\n"
                + (posting.getCity() == null ? "" : posting.getCity()) + "\n"
                + (posting.getSummary() == null ? "" : posting.getSummary());
    }

    private FetchedJob toFetched(JobPosting posting) {
        return new FetchedJob(
                posting.getSource(),
                posting.getExternalId(),
                posting.getTitle(),
                posting.getOrganization(),
                posting.getCity(),
                posting.getUrl(),
                posting.getPublishedAt(),
                posting.getDeadline(),
                posting.getSummary(),
                posting.getSector(),
                posting.isMunicipality()
        );
    }

    private String key(JobPosting posting) {
        return posting.getSource().name() + ":" + posting.getExternalId();
    }

    /** Eski KK modeli: her kadro ayrı ilan (guid#0, guid#1…). Artık tek ilan/guid. */
    private boolean legacyKkPosition(Enums.JobSource source, String externalId) {
        return source == Enums.JobSource.KARIYER_KAPISI
                && externalId != null
                && externalId.indexOf('#') >= 0;
    }

    private void purgeLegacyKkPositions() {
        List<JobPosting> legacy = postings.findLegacyPositionSplits(Enums.JobSource.KARIYER_KAPISI);
        if (legacy.isEmpty()) {
            return;
        }
        for (JobPosting posting : legacy) {
            matches.deleteAll(matches.findByJobId(posting.getId()));
        }
        matches.flush();
        postings.deleteAll(legacy);
        postings.flush();
    }

    private List<FetchedJob> collapseDuplicates(List<FetchedJob> jobs) {
        List<FetchedJob> kept = new ArrayList<>();
        for (FetchedJob job : jobs) {
            int same = -1;
            for (int i = 0; i < kept.size(); i++) {
                if (sameListing(kept.get(i), job)) {
                    same = i;
                    break;
                }
            }
            if (same < 0) {
                kept.add(job);
            } else if (prefer(job, kept.get(same))) {
                kept.set(same, job);
            }
        }
        return kept;
    }

    /** Aynı unvan+kurum (farklı LinkedIn id vb.) tek kart kalsın. */
    private List<JobPosting> collapsePostings(List<JobPosting> jobs) {
        List<JobPosting> kept = new ArrayList<>();
        for (JobPosting job : jobs) {
            int same = -1;
            for (int i = 0; i < kept.size(); i++) {
                if (sameListing(toFetched(kept.get(i)), toFetched(job))) {
                    same = i;
                    break;
                }
            }
            if (same < 0) {
                kept.add(job);
            } else if (preferPosting(job, kept.get(same))) {
                kept.set(same, job);
            }
        }
        return kept;
    }

    private boolean sameListing(FetchedJob left, FetchedJob right) {
        String leftTitle = normTitle(left.title());
        String rightTitle = normTitle(right.title());
        if (leftTitle.isBlank() || rightTitle.isBlank()) {
            return false;
        }
        boolean titles = leftTitle.equals(rightTitle)
                || (leftTitle.length() >= 28 && rightTitle.length() >= 28
                && (leftTitle.contains(rightTitle) || rightTitle.contains(leftTitle)));
        if (!titles) {
            return false;
        }
        String leftOrg = normOrg(left.organization());
        String rightOrg = normOrg(right.organization());
        if (leftOrg.isBlank() || rightOrg.isBlank()) {
            return left.source() == right.source();
        }
        boolean sameOrg = leftOrg.equals(rightOrg) || leftOrg.contains(rightOrg) || rightOrg.contains(leftOrg);
        if (!sameOrg) {
            return false;
        }
        // Kaydetmede yalnız aynı kaynak birleşir; çapraz kaynak (KK + ilan.gov) API'de
        // "yayımlandığı yer" linkleriyle birleştirilir — URL kaybı olmasın.
        return left.source() == right.source();
    }

    private boolean prefer(FetchedJob candidate, FetchedJob current) {
        int candidateText = candidate.summary() == null ? 0 : candidate.summary().length();
        int currentText = current.summary() == null ? 0 : current.summary().length();
        if (candidateText != currentText) {
            return candidateText > currentText;
        }
        return sourceRank(candidate.source()) < sourceRank(current.source());
    }

    private boolean preferPosting(JobPosting candidate, JobPosting current) {
        int candidateText = candidate.getSummary() == null ? 0 : candidate.getSummary().length();
        int currentText = current.getSummary() == null ? 0 : current.getSummary().length();
        if (candidateText != currentText) {
            return candidateText > currentText;
        }
        Instant candidateSeen = candidate.getLastSeenAt();
        Instant currentSeen = current.getLastSeenAt();
        if (candidateSeen != null && currentSeen != null && !candidateSeen.equals(currentSeen)) {
            return candidateSeen.isAfter(currentSeen);
        }
        return sourceRank(candidate.getSource()) < sourceRank(current.getSource());
    }

    private int sourceRank(Enums.JobSource source) {
        return switch (source) {
            case KARIYER_KAPISI -> 0;
            case KAMUILAN -> 1;
            case RESMI_GAZETE -> 2;
            case CSB_YEREL -> 3;
            case ILAN_GOV -> 4;
            case ISKUR -> 5;
            case TUBITAK -> 6;
            case LINKEDIN -> 7;
            case KARIYER_NET -> 8;
        };
    }

    private String normTitle(String value) {
        return TextKit.fold(value)
                .replaceAll("\\d{1,2}\\.\\d{1,2}\\.\\d{4}", " ")
                .replaceAll("[^a-z0-9]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String normOrg(String value) {
        String folded = TextKit.fold(value)
                .replaceAll("[^a-z0-9]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (folded.startsWith("ozel sektor") || folded.equals("kurum belirtilmemis")) {
            return "";
        }
        return folded;
    }

    public record SaveResult(int freshCount, Map<Enums.JobSource, Integer> matchedBySource) {}
}
