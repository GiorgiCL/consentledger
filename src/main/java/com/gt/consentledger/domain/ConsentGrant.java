package com.gt.consentledger.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "consent_grant",
        indexes = {
                @Index(name = "idx_grant_record_grantee_rev_exp", columnList = "record_id,grantee_user_id,revoked_at,expires_at"),
                @Index(name = "idx_grant_grantor_id", columnList = "grantor_id")
        })
public class ConsentGrant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false, foreignKey = @ForeignKey(name = "fk_grant_record"))
    private LedgerRecord record;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "grantor_id", nullable = false, foreignKey = @ForeignKey(name = "fk_grant_grantor"))
    private UserAccount grantor;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "grantee_user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_grant_grantee"))
    private UserAccount grantee;

    @Column(nullable = false, length = 100)
    private String permissions;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public LedgerRecord getRecord() { return record; }
    public void setRecord(LedgerRecord record) { this.record = record; }
    public UserAccount getGrantor() { return grantor; }
    public void setGrantor(UserAccount grantor) { this.grantor = grantor; }
    public UserAccount getGrantee() { return grantee; }
    public void setGrantee(UserAccount grantee) { this.grantee = grantee; }
    public String getPermissions() { return permissions; }
    public void setPermissions(String permissions) { this.permissions = permissions; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public void setRevokedAt(Instant revokedAt) { this.revokedAt = revokedAt; }
    public Instant getCreatedAt() { return createdAt; }
}