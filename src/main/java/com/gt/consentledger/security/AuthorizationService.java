package com.gt.consentledger.security;

import com.gt.consentledger.domain.Permission;
import com.gt.consentledger.repo.ConsentGrantRepository;
import com.gt.consentledger.repo.RecordRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service("authz")
public class AuthorizationService {

    private final RecordRepository records;
    private final ConsentGrantRepository grants;
    private final CurrentUserService currentUser;

    public AuthorizationService(
            RecordRepository records,
            ConsentGrantRepository grants,
            CurrentUserService currentUser
    ) {
        this.records = records;
        this.grants = grants;
        this.currentUser = currentUser;
    }

    public boolean canViewMetadata(Long recordId) {
        return check(recordId, Permission.VIEW_METADATA);
    }

    public boolean canViewContent(Long recordId) {
        return check(recordId, Permission.VIEW_CONTENT);
    }

    public boolean canExport(Long recordId) {
        return check(recordId, Permission.EXPORT);
    }

    private boolean check(Long recordId, Permission permission) {

        var user = currentUser.requireUser();

        if (records.existsByIdAndOwner_Id(recordId, user.getId())) {
            return true;
        }

        return grants.findByRecord_IdAndGrantee_IdAndRevokedAtIsNullAndExpiresAtAfter(
                recordId,
                user.getId(),
                Instant.now()
        ).stream().anyMatch(g -> g.getPermissions().contains(permission));
    }
}