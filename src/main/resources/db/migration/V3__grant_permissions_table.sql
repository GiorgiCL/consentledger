CREATE TABLE consent_grant_permissions (
                                           grant_id BIGINT NOT NULL,
                                           permission VARCHAR(50) NOT NULL,
                                           PRIMARY KEY (grant_id, permission),
                                           CONSTRAINT fk_grant_permissions
                                               FOREIGN KEY (grant_id)
                                                   REFERENCES consent_grant(id)
                                                   ON DELETE CASCADE
);