package com.gt.consentledger.repo;

import com.gt.consentledger.domain.ConsentGrant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface  ConsentGrantRepository extends JpaRepository<ConsentGrant,Long> {
}
