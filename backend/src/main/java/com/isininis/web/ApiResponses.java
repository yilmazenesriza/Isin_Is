package com.isininis.web;

import com.isininis.domain.Enums;
import com.isininis.domain.JobMatch;
import com.isininis.domain.JobPosting;
import com.isininis.domain.MatchReason;
import com.isininis.domain.Profile;
import com.isininis.domain.QueryRun;
import com.isininis.domain.SourceReport;
import com.isininis.query.WorkplaceModes;
import com.isininis.text.SafeUrls;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class ApiResponses {
    private ApiResponses() {}

    public record ProfileResponse(
            Long id,
            String fullName,
            LocalDate birthDate,
            Enums.Gender gender,
            String city,
            List<String> preferredCities,
            Enums.EducationLevel educationLevel,
            String department,
            String university,
            Integer graduationYear,
            Double kpssP1,
            Double kpssP2,
            Double kpssP3,
            Double kpssOnlisans,
            Double kpssOrtaogretim,
            Integer experienceYears,
            String experienceSummary,
            List<String> occupations,
            List<String> osymNitelikCodes,
            Double ydsScore,
            Double alesScore,
            List<String> licenses,
            List<String> skills,
            List<String> programmingLanguages,
            List<String> keywords,
            Enums.Target target,
            boolean disabilityReport,
            boolean ready
    ) {
        public static ProfileResponse from(Profile profile) {
            boolean ready = profile.getId() != null && profile.readyToQuery();
            return new ProfileResponse(
                    profile.getId(),
                    empty(profile.getFullName()),
                    profile.getBirthDate(),
                    Enums.Gender.BELIRTILMEDI,
                    empty(profile.getCity()),
                    profile.getPreferredCities() == null ? List.of() : profile.getPreferredCities(),
                    profile.getEducationLevel() == null ? Enums.EducationLevel.LISANS : profile.getEducationLevel(),
                    empty(profile.getDepartment()),
                    empty(profile.getUniversity()),
                    profile.getGraduationYear(),
                    profile.getKpssP1(),
                    profile.getKpssP2(),
                    profile.getKpssP3(),
                    profile.getKpssOnlisans(),
                    profile.getKpssOrtaogretim(),
                    profile.getExperienceYears(),
                    empty(profile.getExperienceSummary()),
                    profile.getOccupations() == null ? List.of() : profile.getOccupations(),
                    profile.getOsymNitelikCodes() == null ? List.of() : profile.getOsymNitelikCodes(),
                    profile.getYdsScore(),
                    profile.getAlesScore(),
                    profile.getLicenses(),
                    profile.skillSignals(),
                    List.of(),
                    profile.getKeywords() == null ? List.of() : profile.getKeywords(),
                    profile.getTarget() == null ? Enums.Target.HER_IKISI : profile.getTarget(),
                    profile.hasDisabilityReport(),
                    ready
            );
        }

        private static boolean notBlank(String value) {
            return value != null && !value.isBlank();
        }

        private static String empty(String value) {
            return value == null ? "" : value;
        }
    }

    public record ReasonResponse(String code, String label, String detail) {
        static ReasonResponse from(MatchReason reason) {
            return new ReasonResponse(reason.getCode(), reason.getLabel(), reason.getDetail());
        }
    }

    public record JobResponse(
            Long id,
            Enums.JobSource source,
            String title,
            String organization,
            String city,
            String url,
            LocalDate publishedAt,
            LocalDate deadline,
            String summary,
            Enums.Sector sector,
            boolean municipality,
            String workplaceMode
    ) {
        static JobResponse from(JobPosting job) {
            return new JobResponse(job.getId(), job.getSource(), job.getTitle(), job.getOrganization(),
                    job.getCity(), SafeUrls.httpsOnly(job.getUrl()), job.getPublishedAt(), job.getDeadline(), job.getSummary(),
                    job.getSector(), job.isMunicipality(),
                    WorkplaceModes.classify(job.getTitle(), job.getCity(), job.getSummary()));
        }
    }

    public record SourceLinkResponse(Enums.JobSource source, String url) {}

    public record MatchResponse(
            Long id,
            int score,
            String verdict,
            boolean fresh,
            Instant createdAt,
            Instant lastSeenAt,
            JobResponse job,
            List<ReasonResponse> reasons,
            List<SourceLinkResponse> publishedSources
    ) {
        public static MatchResponse from(JobMatch match, Long latestRunId) {
            return from(match, latestRunId, List.of());
        }

        public static MatchResponse from(JobMatch match, Long latestRunId, List<SourceLinkResponse> publishedSources) {
            String verdict = match.getVerdict() == null || match.getVerdict().isBlank() ? "UYGUN" : match.getVerdict();
            List<SourceLinkResponse> links = publishedSources == null || publishedSources.isEmpty()
                    ? defaultSources(match.getJob())
                    : List.copyOf(publishedSources);
            return new MatchResponse(
                    match.getId(),
                    match.getScore(),
                    verdict,
                    latestRunId != null && latestRunId.equals(match.getFirstQueryRunId()),
                    match.getCreatedAt(),
                    match.getLastSeenAt(),
                    JobResponse.from(match.getJob()),
                    match.getReasons().stream().map(ReasonResponse::from).toList(),
                    links
            );
        }

        private static List<SourceLinkResponse> defaultSources(JobPosting job) {
            if (job == null || job.getUrl() == null || job.getUrl().isBlank()) {
                return List.of();
            }
            String safe = SafeUrls.httpsOnly(job.getUrl());
            return safe.isBlank() ? List.of() : List.of(new SourceLinkResponse(job.getSource(), safe));
        }
    }

    public record QueryResponse(
            Long id,
            Instant startedAt,
            Instant finishedAt,
            Enums.QueryStatus status,
            int newMatchCount,
            int totalMatchCount,
            List<SourceReport> sources,
            String publishedWindow,
            String workplaceModes
    ) {
        public static QueryResponse from(QueryRun run) {
            if (run == null) {
                return null;
            }
            return new QueryResponse(run.getId(), run.getStartedAt(), run.getFinishedAt(), run.getStatus(),
                    run.getNewMatchCount(), run.getTotalMatchCount(),
                    run.getSources() == null ? List.of() : run.getSources(),
                    run.getPublishedWindow() == null ? "" : run.getPublishedWindow(),
                    run.getWorkplaceModes() == null ? "" : run.getWorkplaceModes());
        }
    }
}
