package com.isininis.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "app_users")
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(length = 100)
    private String passwordHash;

    @Column(unique = true, length = 80)
    private String googleSubject;

    private Instant createdAt = Instant.now();

    private Instant privacyAcceptedAt;

    private Instant termsAcceptedAt;

    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean admin = false;

    @Column(nullable = false, columnDefinition = "boolean not null default true")
    private boolean active = true;

    private Instant lastLoginAt;

    private Instant lastLogoutAt;

    @Column(nullable = false, columnDefinition = "integer not null default 0")
    private int sessionEpoch = 0;

    @Column(nullable = false, columnDefinition = "boolean not null default true")
    private boolean emailVerified = true;

    private Instant subscriptionUntil;

    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean subscriptionCancelAtPeriodEnd = false;

    private Instant subscriptionInterestAt;

    private Instant lastMatchAlertAt;

    private Instant lastDeadlineAlertAt;

    @Column(nullable = false, columnDefinition = "boolean not null default true")
    private boolean matchAlertsEnabled = true;

    @Column(nullable = false, columnDefinition = "boolean not null default true")
    private boolean deadlineAlertsEnabled = true;

    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean digestEnabled = false;

    @Column(nullable = false, columnDefinition = "integer not null default 8")
    private int digestHour = 8;

    @Column(nullable = false, columnDefinition = "integer not null default 15")
    private int digestMinute = 15;

    private Instant lastDigestAt;

    private Instant digestSettingsChangedAt;

    @Column(nullable = false, length = 8, columnDefinition = "varchar(8) not null default ''")
    private String digestPublishedWindow = "";

    @Column(nullable = false, length = 40, columnDefinition = "varchar(40) not null default ''")
    private String digestWorkplaceModes = "";

    @Column(nullable = false, length = 240, columnDefinition = "varchar(240) not null default ''")
    private String digestSources = "";

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getGoogleSubject() { return googleSubject; }
    public void setGoogleSubject(String googleSubject) { this.googleSubject = googleSubject; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getPrivacyAcceptedAt() { return privacyAcceptedAt; }
    public void setPrivacyAcceptedAt(Instant privacyAcceptedAt) { this.privacyAcceptedAt = privacyAcceptedAt; }
    public Instant getTermsAcceptedAt() { return termsAcceptedAt; }
    public void setTermsAcceptedAt(Instant termsAcceptedAt) { this.termsAcceptedAt = termsAcceptedAt; }
    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Instant lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    public Instant getLastLogoutAt() { return lastLogoutAt; }
    public void setLastLogoutAt(Instant lastLogoutAt) { this.lastLogoutAt = lastLogoutAt; }
    public int getSessionEpoch() { return sessionEpoch; }
    public void setSessionEpoch(int sessionEpoch) { this.sessionEpoch = sessionEpoch; }
    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
    public Instant getSubscriptionUntil() { return subscriptionUntil; }
    public void setSubscriptionUntil(Instant subscriptionUntil) { this.subscriptionUntil = subscriptionUntil; }
    public boolean isSubscriptionCancelAtPeriodEnd() { return subscriptionCancelAtPeriodEnd; }
    public void setSubscriptionCancelAtPeriodEnd(boolean subscriptionCancelAtPeriodEnd) { this.subscriptionCancelAtPeriodEnd = subscriptionCancelAtPeriodEnd; }
    public Instant getSubscriptionInterestAt() { return subscriptionInterestAt; }
    public void setSubscriptionInterestAt(Instant subscriptionInterestAt) { this.subscriptionInterestAt = subscriptionInterestAt; }
    public Instant getLastMatchAlertAt() { return lastMatchAlertAt; }
    public void setLastMatchAlertAt(Instant lastMatchAlertAt) { this.lastMatchAlertAt = lastMatchAlertAt; }
    public Instant getLastDeadlineAlertAt() { return lastDeadlineAlertAt; }
    public void setLastDeadlineAlertAt(Instant lastDeadlineAlertAt) { this.lastDeadlineAlertAt = lastDeadlineAlertAt; }
    public boolean isMatchAlertsEnabled() { return matchAlertsEnabled; }
    public void setMatchAlertsEnabled(boolean matchAlertsEnabled) { this.matchAlertsEnabled = matchAlertsEnabled; }
    public boolean isDeadlineAlertsEnabled() { return deadlineAlertsEnabled; }
    public void setDeadlineAlertsEnabled(boolean deadlineAlertsEnabled) { this.deadlineAlertsEnabled = deadlineAlertsEnabled; }
    public boolean isDigestEnabled() { return digestEnabled; }
    public void setDigestEnabled(boolean digestEnabled) { this.digestEnabled = digestEnabled; }
    public int getDigestHour() { return digestHour; }
    public void setDigestHour(int digestHour) { this.digestHour = digestHour; }
    public int getDigestMinute() { return digestMinute; }
    public void setDigestMinute(int digestMinute) { this.digestMinute = digestMinute; }
    public Instant getLastDigestAt() { return lastDigestAt; }
    public void setLastDigestAt(Instant lastDigestAt) { this.lastDigestAt = lastDigestAt; }
    public Instant getDigestSettingsChangedAt() { return digestSettingsChangedAt; }
    public void setDigestSettingsChangedAt(Instant digestSettingsChangedAt) { this.digestSettingsChangedAt = digestSettingsChangedAt; }
    public String getDigestPublishedWindow() { return digestPublishedWindow; }
    public void setDigestPublishedWindow(String digestPublishedWindow) { this.digestPublishedWindow = digestPublishedWindow; }
    public String getDigestWorkplaceModes() { return digestWorkplaceModes; }
    public void setDigestWorkplaceModes(String digestWorkplaceModes) { this.digestWorkplaceModes = digestWorkplaceModes; }
    public String getDigestSources() { return digestSources; }
    public void setDigestSources(String digestSources) { this.digestSources = digestSources; }
}
