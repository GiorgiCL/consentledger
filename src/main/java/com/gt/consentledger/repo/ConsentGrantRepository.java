package com.gt.consentledger.repo;

import com.gt.consentledger.domain.ConsentGrant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface  ConsentGrantRepository extends JpaRepository<ConsentGrant,Long> {
    List<ConsentGrant> findByRecord_IdAndGrantee_IdAndRevokedAtIsNullAndExpiresAtAfter(
            Long recordId,
            Long granteeId,
            Instant now
    );
}
