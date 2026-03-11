package com.gt.consentledger.service;

import com.gt.consentledger.domain.LedgerRecord;
import com.gt.consentledger.domain.Sensitivity;
import com.gt.consentledger.repo.RecordRepository;
import com.gt.consentledger.security.CurrentUserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecordService {

    private final RecordRepository records;
    private final CurrentUserService currentUser;

    public RecordService(RecordRepository records, CurrentUserService currentUser) {
        this.records = records;
        this.currentUser = currentUser;
    }

    @Transactional
    public Long create(String title, Sensitivity sensitivity, String content) {
        var user = currentUser.requireUser();

        LedgerRecord r = new LedgerRecord();
        r.setOwner(user);
        r.setTitle(title);
        r.setSensitivity(sensitivity);
        r.setContent(content);

        return records.save(r).getId();
    }

    @Transactional(readOnly = true)
    public List<LedgerRecord> listMine() {
        var user = currentUser.requireUser();
        return records.findAllByOwner_IdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional(readOnly = true)
    public LedgerRecord getMineOrThrow(Long recordId) {
        var user = currentUser.requireUser();
        return records.findByIdAndOwner_Id(recordId, user.getId())
                .orElseThrow(() -> new AccessDeniedException("Not allowed"));
    }

    @Transactional(readOnly = true)
    public String getMineContent(Long recordId) {

        return getMineOrThrow(recordId).getContent();
    }
    @Transactional(readOnly = true)
    @PreAuthorize("@authz.canViewMetadata(#recordId)")
    public LedgerRecord getMetadata(Long recordId) {
        return records.findById(recordId).orElseThrow();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("@authz.canViewContent(#recordId)")
    public String getContent(Long recordId) {
        return records.findById(recordId).orElseThrow().getContent();
    }
}