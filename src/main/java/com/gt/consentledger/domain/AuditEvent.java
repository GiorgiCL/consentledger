package com.gt.consentledger.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_event",
        indexes = {
                @Index(name = "idx_audit_ts", columnList = "ts"),
                @Index(name = "idx_audit_actor", columnList = "actor_user_id,ts"),
                @Index(name = "idx_audit_subject", columnList = "subject_user_id,ts")
        },
        uniqueConstraints = @UniqueConstraint(name = "uk_audit_event_hash", columnNames = "event_hash"))
public class AuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ts", nullable = false, updatable = false)
    private Instant timestamp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_user_id", foreignKey = @ForeignKey(name = "fk_audit_actor"))
    private UserAccount actor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_user_id", foreignKey = @ForeignKey(name = "fk_audit_subject"))
    private UserAccount subject;

    @Column(nullable = false, length = 80)
    private String action;

    @Column(name = "target_type", nullable = false, length = 40)
    private String targetType;

    @Column(name = "target_id", length = 80)
    private String targetId;

    @Column(nullable = false, length = 20)
    private String outcome;

    @Column(length = 45)
    private String ip;

    @Column(name = "user_agent", length = 300)
    private String userAgent;

    @Column(name = "details_json", columnDefinition = "JSON")
    private String detailsJson;

    @Column(name = "prev_hash", columnDefinition = "BINARY(32)")
    private byte[] prevHash;

    @Column(name = "event_hash", nullable = false, columnDefinition = "BINARY(32)")
    private byte[] eventHash;

    @PrePersist
    void prePersist() {
        if (timestamp == null) timestamp = Instant.now();
    }

    // getters/setters (minimal)
    public Long getId() { return id; }
    public Instant getTimestamp() { return timestamp; }
    public UserAccount getActor() { return actor; }
    public void setActor(UserAccount actor) { this.actor = actor; }
    public UserAccount getSubject() { return subject; }
    public void setSubject(UserAccount subject) { this.subject = subject; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public String getDetailsJson() { return detailsJson; }
    public void setDetailsJson(String detailsJson) { this.detailsJson = detailsJson; }
    public byte[] getPrevHash() { return prevHash; }
    public void setPrevHash(byte[] prevHash) { this.prevHash = prevHash; }
    public byte[] getEventHash() { return eventHash; }
    public void setEventHash(byte[] eventHash) { this.eventHash = eventHash; }
}