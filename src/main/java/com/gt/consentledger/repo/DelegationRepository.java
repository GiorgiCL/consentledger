package com.gt.consentledger.repo;

import com.gt.consentledger.domain.Delegation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DelegationRepository extends JpaRepository<Delegation,Long> {
}
