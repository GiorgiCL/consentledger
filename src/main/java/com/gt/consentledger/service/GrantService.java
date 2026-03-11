package com.gt.consentledger.service;

import com.gt.consentledger.domain.*;
import com.gt.consentledger.repo.*;
import com.gt.consentledger.security.CurrentUserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
public class GrantService {

    private final ConsentGrantRepository grants;
    private final RecordRepository records;
    private final UserAccountRepository users;
    private final CurrentUserService currentUser;

    public GrantService(
            ConsentGrantRepository grants,
            RecordRepository records,
            UserAccountRepository users,
            CurrentUserService currentUser
    ) {
        this.grants = grants;
        this.records = records;
        this.users = users;
        this.currentUser = currentUser;
    }

    public Long create(Long recordId, Long granteeUserId, Set<Permission> permissions, Instant expiresAt) {

        var owner = currentUser.requireUser();

        var record = records.findById(recordId).orElseThrow();

        if (!record.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("Not owner");
        }

        var grantee = users.findById(granteeUserId).orElseThrow();

        ConsentGrant g = new ConsentGrant();
        g.setRecord(record);
        g.setGrantor(owner);
        g.setGrantee(grantee);
        g.setPermissions(permissions);
        g.setExpiresAt(expiresAt);

        return grants.save(g).getId();
    }

    public void revoke(Long grantId) {

        var user = currentUser.requireUser();

        var g = grants.findById(grantId).orElseThrow();

        if (!g.getGrantor().getId().equals(user.getId())) {
            throw new AccessDeniedException("Not owner");
        }

        g.setRevokedAt(Instant.now());

        grants.save(g);
    }
}