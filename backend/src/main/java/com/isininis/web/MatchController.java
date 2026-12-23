package com.isininis.web;

import com.isininis.domain.Enums;
import com.isininis.domain.JobMatch;
import com.isininis.domain.JobPosting;
import com.isininis.profile.ProfileService;
import com.isininis.query.Deadlines;
import com.isininis.query.ListingIdentity;
import com.isininis.query.QueryService;
import com.isininis.repo.JobMatchRepository;
import com.isininis.text.Cities;
import com.isininis.text.SafeUrls;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final ProfileService profiles;
    private final QueryService queries;
    private final JobMatchRepository matches;

    public MatchController(ProfileService profiles, QueryService queries, JobMatchRepository matches) {
        this.profiles = profiles;
        this.queries = queries;
        this.matches = matches;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ApiResponses.MatchResponse> list(@RequestParam(required = false) String source,
                                                 @RequestParam(required = false) String sector) {
        var profile = profiles.current();
        if (profile.getId() == null) {
            return List.of();
        }
        Long latestId = queries.latest() == null ? null : queries.latest().getId();
        List<JobMatch> all = matches.findByProfileId(profile.getId()).stream()
                .filter(match -> Deadlines.stillOpen(match.getJob().getDeadline()))
                .filter(match -> allowedCity(profile, match.getJob()))
                .sorted(Comparator.comparingInt(JobMatch::getScore).reversed()
                        .thenComparing(JobMatch::getLastSeenAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        return mergeClusters(all).stream()
                .filter(cluster -> matchesSource(cluster, source))
                .filter(cluster -> matchesSector(cluster, sector))
                .map(cluster -> toResponse(cluster, latestId))
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ApiResponses.MatchResponse one(@PathVariable Long id) {
        var profile = profiles.current();
        if (profile.getId() == null) {
            throw new IllegalArgumentException("İlan kaydı bulunamadı.");
        }
        JobMatch match = matches.findByIdAndProfileId(id, profile.getId())
                .orElseThrow(() -> new IllegalArgumentException("İlan kaydı bulunamadı."));
        if (!Deadlines.stillOpen(match.getJob().getDeadline()) || !allowedCity(profile, match.getJob())) {
            throw new IllegalArgumentException("İlan kaydı bulunamadı.");
        }
        Long latestId = queries.latest() == null ? null : queries.latest().getId();
        Long profileId = profile.getId();
        List<JobMatch> siblings = matches.findByProfileId(profileId).stream()
                .filter(item -> Deadlines.stillOpen(item.getJob().getDeadline()))
                .filter(item -> allowedCity(profile, item.getJob()))
                .toList();
        for (Cluster cluster : mergeClusters(siblings)) {
            if (cluster.members.stream().anyMatch(m -> id.equals(m.getId()))) {
                return toResponse(cluster, latestId);
            }
        }
        return ApiResponses.MatchResponse.from(match, latestId);
    }

    private List<Cluster> mergeClusters(List<JobMatch> input) {
        List<Cluster> clusters = new ArrayList<>();
        for (JobMatch match : input) {
            Cluster hit = null;
            for (Cluster cluster : clusters) {
                if (ListingIdentity.sameAnnouncement(cluster.primary.getJob(), match.getJob())
                        || cluster.members.stream().anyMatch(m -> ListingIdentity.sameAnnouncement(m.getJob(), match.getJob()))) {
                    hit = cluster;
                    break;
                }
            }
            if (hit == null) {
                clusters.add(new Cluster(match));
            } else {
                hit.add(match);
            }
        }
        return clusters;
    }

    private ApiResponses.MatchResponse toResponse(Cluster cluster, Long latestId) {
        return ApiResponses.MatchResponse.from(cluster.primary, latestId, publishedSources(cluster));
    }

    private List<ApiResponses.SourceLinkResponse> publishedSources(Cluster cluster) {
        Map<Enums.JobSource, String> bySource = new LinkedHashMap<>();
        List<JobMatch> ordered = new ArrayList<>(cluster.members);
        ordered.sort(Comparator
                .comparingInt((JobMatch m) -> sourceRank(m.getJob().getSource()))
                .thenComparing(JobMatch::getScore, Comparator.reverseOrder()));
        for (JobMatch member : ordered) {
            JobPosting job = member.getJob();
            String safe = SafeUrls.httpsOnly(job.getUrl());
            if (safe.isBlank()) {
                continue;
            }
            bySource.putIfAbsent(job.getSource(), safe);
        }
        List<ApiResponses.SourceLinkResponse> links = new ArrayList<>();
        for (Map.Entry<Enums.JobSource, String> entry : bySource.entrySet()) {
            links.add(new ApiResponses.SourceLinkResponse(entry.getKey(), entry.getValue()));
        }
        return links;
    }

    private boolean allowedCity(com.isininis.domain.Profile profile, JobPosting job) {
        String text = (job.getTitle() == null ? "" : job.getTitle()) + "\n"
                + (job.getOrganization() == null ? "" : job.getOrganization()) + "\n"
                + (job.getCity() == null ? "" : job.getCity()) + "\n"
                + (job.getSummary() == null ? "" : job.getSummary());
        return Cities.allowed(profile.getPreferredCities(), job.getCity(), text);
    }

    private boolean matchesSource(Cluster cluster, String source) {
        if (source == null || source.isBlank()) {
            return true;
        }
        return cluster.members.stream()
                .anyMatch(m -> m.getJob().getSource().name().equalsIgnoreCase(source));
    }

    private boolean matchesSector(Cluster cluster, String sector) {
        if (sector == null || sector.isBlank()) {
            return true;
        }
        return cluster.members.stream()
                .anyMatch(m -> m.getJob().getSector().name().equalsIgnoreCase(sector));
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

    private static final class Cluster {
        private JobMatch primary;
        private final List<JobMatch> members = new ArrayList<>();
        private final Set<Long> ids = new LinkedHashSet<>();

        private Cluster(JobMatch first) {
            this.primary = first;
            add(first);
        }

        private void add(JobMatch match) {
            if (match.getId() != null && !ids.add(match.getId())) {
                return;
            }
            members.add(match);
            if (prefer(match, primary)) {
                primary = match;
            }
        }

        private static boolean prefer(JobMatch candidate, JobMatch current) {
            int sourceDelta = rank(candidate) - rank(current);
            if (sourceDelta != 0) {
                return sourceDelta < 0;
            }
            if (candidate.getScore() != current.getScore()) {
                return candidate.getScore() > current.getScore();
            }
            int leftSummary = current.getJob().getSummary() == null ? 0 : current.getJob().getSummary().length();
            int rightSummary = candidate.getJob().getSummary() == null ? 0 : candidate.getJob().getSummary().length();
            return rightSummary > leftSummary;
        }

        private static int rank(JobMatch match) {
            return switch (match.getJob().getSource()) {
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
    }
}
