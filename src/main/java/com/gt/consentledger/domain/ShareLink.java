package com.gt.consentledger.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "share_link",
        indexes = {
                @Index(name = "idx_share_link_expires_used", columnList = "expires_at,used_at"),
                @Index(name = "idx_share_link_record_id", columnList = "record_id")
        })
public class ShareLink {

    @Id
    @Column(length = 36)
    private String id; // UUID string

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false, foreignKey = @ForeignKey(name = "fk_share_link_record"))
    private Record record;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false, foreignKey = @ForeignKey(name = "fk_share_link_creator"))
    private UserAccount createdBy;

    @Column(name = "secret_hash", nullable = false, columnDefinition = "BINARY(32)")
    private byte[] secretHash;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "one_time", nullable = false)
    private boolean oneTime;

    @Column(name = "used_at")
    private Instant usedAt;

    @Column(nullable = false, length = 50)
    private String permissions;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }

    // getters/setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Record getRecord() { return record; }
    public void setRecord(Record record) { this.record = record; }
    public UserAccount getCreatedBy() { return createdBy; }
    public void setCreatedBy(UserAccount createdBy) { this.createdBy = createdBy; }
    public byte[] getSecretHash() { return secretHash; }
    public void setSecretHash(byte[] secretHash) { this.secretHash = secretHash; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public boolean isOneTime() { return oneTime; }
    public void setOneTime(boolean oneTime) { this.oneTime = oneTime; }
    public Instant getUsedAt() { return usedAt; }
    public void setUsedAt(Instant usedAt) { this.usedAt = usedAt; }
    public String getPermissions() { return permissions; }
    public void setPermissions(String permissions) { this.permissions = permissions; }
    public Instant getCreatedAt() { return createdAt; }
}