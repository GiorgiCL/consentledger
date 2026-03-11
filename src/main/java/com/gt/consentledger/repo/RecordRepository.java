package com.gt.consentledger.repo;

import com.gt.consentledger.domain.LedgerRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecordRepository extends JpaRepository<LedgerRecord,Long> {
List<LedgerRecord> findAllByOwner_IdOrderByCreatedAtDesc(Long ownerId);
Optional<LedgerRecord> findByIdAndOwner_Id(Long id, Long ownerId);
    boolean existsByIdAndOwner_Id(Long id, Long ownerId);
}
