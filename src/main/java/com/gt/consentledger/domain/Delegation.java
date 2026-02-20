package com.gt.consentledger.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "delegation",
        indexes = @Index(name = "idx_delegation_principal_delegate",
                columnList = "principal_user_id,delegate_user_id,revoked_at,expires_at"))
public class Delegation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "principal_user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_delegation_principal"))
    private UserAccount principal;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "delegate_user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_delegation_delegate"))
    private UserAccount delegate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DelegationScope scope;

    @Column(name = "can_share", nullable = false)
    private boolean canShare;

    @Column(name = "can_revoke", nullable = false)
    private boolean canRevoke;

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

    // getters/setters
    public Long getId() { return id; }
    public UserAccount getPrincipal() { return principal; }
    public void setPrincipal(UserAccount principal) { this.principal = principal; }
    public UserAccount getDelegate() { return delegate; }
    public void setDelegate(UserAccount delegate) { this.delegate = delegate; }
    public DelegationScope getScope() { return scope; }
    public void setScope(DelegationScope scope) { this.scope = scope; }
    public boolean isCanShare() { return canShare; }
    public void setCanShare(boolean canShare) { this.canShare = canShare; }
    public boolean isCanRevoke() { return canRevoke; }
    public void setCanRevoke(boolean canRevoke) { this.canRevoke = canRevoke; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public void setRevokedAt(Instant revokedAt) { this.revokedAt = revokedAt; }
    public Instant getCreatedAt() { return createdAt; }
}