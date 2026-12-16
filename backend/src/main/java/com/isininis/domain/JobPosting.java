package com.isininis.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "job_postings", uniqueConstraints = @UniqueConstraint(columnNames = {"source", "externalId"}))
public class JobPosting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Enums.JobSource source;

    @Column(nullable = false, length = 600)
    private String externalId;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(length = 400)
    private String organization;

    private String city;

    @Column(length = 1000)
    private String url;

    private LocalDate publishedAt;
    private LocalDate deadline;

    @Column(length = 8000)
    private String summary;

    @Enumerated(EnumType.STRING)
    private Enums.Sector sector;

    private boolean municipality;
    private Instant firstSeenAt = Instant.now();
    private Instant lastSeenAt = Instant.now();

    public Long getId() { return id; }
    public Enums.JobSource getSource() { return source; }
    public void setSource(Enums.JobSource source) { this.source = source; }
    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public LocalDate getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDate publishedAt) { this.publishedAt = publishedAt; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public Enums.Sector getSector() { return sector; }
    public void setSector(Enums.Sector sector) { this.sector = sector; }
    public boolean isMunicipality() { return municipality; }
    public void setMunicipality(boolean municipality) { this.municipality = municipality; }
    public Instant getFirstSeenAt() { return firstSeenAt; }
    public void setFirstSeenAt(Instant firstSeenAt) { this.firstSeenAt = firstSeenAt; }
    public Instant getLastSeenAt() { return lastSeenAt; }
    public void setLastSeenAt(Instant lastSeenAt) { this.lastSeenAt = lastSeenAt; }
}
