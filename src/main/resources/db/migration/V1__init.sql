-- V1__init.sql (MySQL 8)

CREATE TABLE user_account (
                              id BIGINT NOT NULL AUTO_INCREMENT,
                              email VARCHAR(255) NOT NULL,
                              password_hash VARCHAR(255) NOT NULL,
                              roles VARCHAR(255) NOT NULL,
                              enabled BOOLEAN NOT NULL DEFAULT TRUE,
                              created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                              PRIMARY KEY (id),
                              UNIQUE KEY uk_user_account_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE record (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        owner_id BIGINT NOT NULL,
                        title VARCHAR(200) NOT NULL,
                        sensitivity VARCHAR(10) NOT NULL,
                        content TEXT NOT NULL,
                        created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                        PRIMARY KEY (id),
                        KEY idx_record_owner_id (owner_id),
                        CONSTRAINT fk_record_owner
                            FOREIGN KEY (owner_id) REFERENCES user_account(id)
                                ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE consent_grant (
                               id BIGINT NOT NULL AUTO_INCREMENT,
                               record_id BIGINT NOT NULL,
                               grantor_id BIGINT NOT NULL,
                               grantee_user_id BIGINT NOT NULL,
                               permissions VARCHAR(100) NOT NULL,
                               expires_at TIMESTAMP(6) NULL,
                               revoked_at TIMESTAMP(6) NULL,
                               created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                               PRIMARY KEY (id),
                               KEY idx_grant_record_grantee_rev_exp (record_id, grantee_user_id, revoked_at, expires_at),
                               KEY idx_grant_grantor_id (grantor_id),
                               CONSTRAINT fk_grant_record
                                   FOREIGN KEY (record_id) REFERENCES record(id)
                                       ON DELETE RESTRICT ON UPDATE CASCADE,
                               CONSTRAINT fk_grant_grantor
                                   FOREIGN KEY (grantor_id) REFERENCES user_account(id)
                                       ON DELETE RESTRICT ON UPDATE CASCADE,
                               CONSTRAINT fk_grant_grantee
                                   FOREIGN KEY (grantee_user_id) REFERENCES user_account(id)
                                       ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE share_link (
                            id CHAR(36) NOT NULL,
                            record_id BIGINT NOT NULL,
                            created_by_id BIGINT NOT NULL,
                            secret_hash BINARY(32) NOT NULL,
                            expires_at TIMESTAMP(6) NULL,
                            one_time BOOLEAN NOT NULL DEFAULT FALSE,
                            used_at TIMESTAMP(6) NULL,
                            permissions VARCHAR(50) NOT NULL,
                            created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                            PRIMARY KEY (id),
                            KEY idx_share_link_expires_used (expires_at, used_at),
                            KEY idx_share_link_record_id (record_id),
                            CONSTRAINT fk_share_link_record
                                FOREIGN KEY (record_id) REFERENCES record(id)
                                    ON DELETE RESTRICT ON UPDATE CASCADE,
                            CONSTRAINT fk_share_link_creator
                                FOREIGN KEY (created_by_id) REFERENCES user_account(id)
                                    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE delegation (
                            id BIGINT NOT NULL AUTO_INCREMENT,
                            principal_user_id BIGINT NOT NULL,
                            delegate_user_id BIGINT NOT NULL,
                            scope VARCHAR(20) NOT NULL,
                            can_share BOOLEAN NOT NULL DEFAULT FALSE,
                            can_revoke BOOLEAN NOT NULL DEFAULT FALSE,
                            expires_at TIMESTAMP(6) NULL,
                            revoked_at TIMESTAMP(6) NULL,
                            created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                            PRIMARY KEY (id),
                            KEY idx_delegation_principal_delegate (principal_user_id, delegate_user_id, revoked_at, expires_at),
                            CONSTRAINT fk_delegation_principal
                                FOREIGN KEY (principal_user_id) REFERENCES user_account(id)
                                    ON DELETE RESTRICT ON UPDATE CASCADE,
                            CONSTRAINT fk_delegation_delegate
                                FOREIGN KEY (delegate_user_id) REFERENCES user_account(id)
                                    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE audit_event (
                             id BIGINT NOT NULL AUTO_INCREMENT,
                             ts TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                             actor_user_id BIGINT NULL,
                             subject_user_id BIGINT NULL,
                             action VARCHAR(80) NOT NULL,
                             target_type VARCHAR(40) NOT NULL,
                             target_id VARCHAR(80) NULL,
                             outcome VARCHAR(20) NOT NULL,
                             ip VARCHAR(45) NULL,
                             user_agent VARCHAR(300) NULL,
                             details_json JSON NULL,
                             prev_hash BINARY(32) NULL,
                             event_hash BINARY(32) NOT NULL,
                             PRIMARY KEY (id),
                             KEY idx_audit_ts (ts),
                             KEY idx_audit_actor (actor_user_id, ts),
                             KEY idx_audit_subject (subject_user_id, ts),
                             UNIQUE KEY uk_audit_event_hash (event_hash),
                             CONSTRAINT fk_audit_actor
                                 FOREIGN KEY (actor_user_id) REFERENCES user_account(id)
                                     ON DELETE SET NULL ON UPDATE CASCADE,
                             CONSTRAINT fk_audit_subject
                                 FOREIGN KEY (subject_user_id) REFERENCES user_account(id)
                                     ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;