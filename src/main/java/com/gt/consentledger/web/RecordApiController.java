package com.gt.consentledger.web;

import com.gt.consentledger.domain.LedgerRecord;
import com.gt.consentledger.domain.Sensitivity;
import com.gt.consentledger.service.RecordService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/records")
@Validated
public class RecordApiController {

    private final RecordService recordService;

    public RecordApiController(RecordService recordService) {
        this.recordService = recordService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateRecordResponse create(@RequestBody @Validated CreateRecordRequest req) {
        Long id = recordService.create(req.title, req.sensitivity, req.content);
        return new CreateRecordResponse(id);
    }

    @GetMapping
    public List<RecordMetadataResponse> listMine() {
        return recordService.listMine().stream().map(RecordMetadataResponse::from).toList();
    }

    @GetMapping("/{id}")
    public RecordMetadataResponse getMetadata(@PathVariable Long id) {
        return RecordMetadataResponse.from(recordService.getMineOrThrow(id));
    }

    @GetMapping("/{id}/content")
    public RecordContentResponse getContent(@PathVariable Long id) {
        return new RecordContentResponse(id, recordService.getMineContent(id));
    }

    public static class CreateRecordRequest {
        @NotBlank @Size(max = 200)
        public String title;

        @NotNull
        public Sensitivity sensitivity;

        @NotBlank
        public String content;
    }

    public record CreateRecordResponse(Long id) { }

    public record RecordMetadataResponse(Long id, String title, Sensitivity sensitivity, Instant createdAt) {
        static RecordMetadataResponse from(LedgerRecord r) {
            return new RecordMetadataResponse(r.getId(), r.getTitle(), r.getSensitivity(), r.getCreatedAt());
        }
    }

    public record RecordContentResponse(Long id, String content) { }
}