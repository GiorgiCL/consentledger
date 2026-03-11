package com.gt.consentledger.web;

import com.gt.consentledger.domain.Permission;
import com.gt.consentledger.service.GrantService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Set;

@RestController
@RequestMapping("/api/grants")
public class GrantApiController {

    private final GrantService grants;

    public GrantApiController(GrantService grants) {
        this.grants = grants;
    }

    @PostMapping("/records/{recordId}")
    public Long create(
            @PathVariable Long recordId,
            @RequestParam Long granteeUserId,
            @RequestParam Set<Permission> permissions,
            @RequestParam Instant expiresAt
    ) {
        return grants.create(recordId, granteeUserId, permissions, expiresAt);
    }

    @PostMapping("/{grantId}/revoke")
    public void revoke(@PathVariable Long grantId) {
        grants.revoke(grantId);
    }
}