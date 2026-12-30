package com.isininis.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

/** A member's ordered merkezi atama preference list for one ÖSYM guide. */
@Entity
@Table(name = "merkezi_preference_lists", uniqueConstraints = {
        @UniqueConstraint(name = "uk_merkezi_preference_user_catalog", columnNames = {"user_id", "catalog_code"})
})
public class MerkeziPreferenceList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UserAccount user;

    @Column(name = "catalog_code", nullable = false, length = 40)
    private String catalogCode;

    /** Comma-separated cadre codes in preference order. */
    @Column(nullable = false, length = 1000)
    private String codes = "";

    @Column(nullable = false)
    private long revision;

    @Column(nullable = false)
    private Instant updatedAt;

    public Long getId() { return id; }
    public UserAccount getUser() { return user; }
    public void setUser(UserAccount user) { this.user = user; }
    public String getCatalogCode() { return catalogCode; }
    public void setCatalogCode(String catalogCode) { this.catalogCode = catalogCode; }
    public List<String> codeList() {
        return codes == null || codes.isEmpty() ? List.of() : Arrays.asList(codes.split(","));
    }
    public void setCodeList(List<String> list) { this.codes = String.join(",", list); }
    public long getRevision() { return revision; }
    public void setRevision(long revision) { this.revision = revision; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
