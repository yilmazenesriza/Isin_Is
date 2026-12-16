package com.isininis.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_matches", uniqueConstraints = @UniqueConstraint(columnNames = {"profile_id", "job_id"}))
public class JobMatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id")
    private Profile profile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id")
    private JobPosting job;

    private int score;
    /** UYGUN or KONTROL — listed matches only. */
    @Column(length = 16)
    private String verdict = "UYGUN";
    private Long firstQueryRunId;
    private Long lastQueryRunId;
    private Instant createdAt = Instant.now();
    private Instant lastSeenAt = Instant.now();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "match_id")
    private List<MatchReason> reasons = new ArrayList<>();

    public Long getId() { return id; }
    public Profile getProfile() { return profile; }
    public void setProfile(Profile profile) { this.profile = profile; }
    public JobPosting getJob() { return job; }
    public void setJob(JobPosting job) { this.job = job; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getVerdict() { return verdict; }
    public void setVerdict(String verdict) { this.verdict = verdict; }
    public Long getFirstQueryRunId() { return firstQueryRunId; }
    public void setFirstQueryRunId(Long firstQueryRunId) { this.firstQueryRunId = firstQueryRunId; }
    public Long getLastQueryRunId() { return lastQueryRunId; }
    public void setLastQueryRunId(Long lastQueryRunId) { this.lastQueryRunId = lastQueryRunId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getLastSeenAt() { return lastSeenAt; }
    public void setLastSeenAt(Instant lastSeenAt) { this.lastSeenAt = lastSeenAt; }
    public List<MatchReason> getReasons() { return reasons; }
    public void setReasons(List<MatchReason> reasons) { this.reasons = reasons; }
}
