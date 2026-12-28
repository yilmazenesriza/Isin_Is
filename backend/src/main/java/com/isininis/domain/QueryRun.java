package com.isininis.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "query_runs")
public class QueryRun {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long profileId;

    private Instant startedAt = Instant.now();
    private Instant finishedAt;

    @Enumerated(EnumType.STRING)
    private Enums.QueryStatus status = Enums.QueryStatus.RUNNING;

    private int newMatchCount;
    private int totalMatchCount;

    @Column(length = 8)
    private String publishedWindow = "";

    @Column(length = 40)
    private String workplaceModes = "";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<SourceReport> sources = new ArrayList<>();

    public Long getId() { return id; }
    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
    public Enums.QueryStatus getStatus() { return status; }
    public void setStatus(Enums.QueryStatus status) { this.status = status; }
    public int getNewMatchCount() { return newMatchCount; }
    public void setNewMatchCount(int newMatchCount) { this.newMatchCount = newMatchCount; }
    public int getTotalMatchCount() { return totalMatchCount; }
    public void setTotalMatchCount(int totalMatchCount) { this.totalMatchCount = totalMatchCount; }
    public List<SourceReport> getSources() { return sources; }
    public void setSources(List<SourceReport> sources) { this.sources = sources; }
    public String getPublishedWindow() { return publishedWindow; }
    public void setPublishedWindow(String publishedWindow) { this.publishedWindow = publishedWindow; }
    public String getWorkplaceModes() { return workplaceModes == null ? "" : workplaceModes; }
    public void setWorkplaceModes(String workplaceModes) { this.workplaceModes = workplaceModes; }
}
