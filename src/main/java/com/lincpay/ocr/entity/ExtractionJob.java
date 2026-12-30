package com.lincpay.ocr.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "extraction_jobs")
@Data
public class ExtractionJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable=false)
    private UUID id;

    @Column(name = "document_type", nullable = false, length = 20)
    private String documentType;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "original_filename", length = 255)
    private String originalFilename;

    @Column(name = "file_hash", nullable = false, length = 64)
    private String fileHash;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 100)
    private String idempotencyKey;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "worker_id", length = 100)
    private String workerId;

    private OffsetDateTime lastHeartbeatAt;

    private OffsetDateTime leaseUntil;

    private OffsetDateTime nextRetryAt;

    @Column(name = "error_code", length = 100)
    private String errorCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

}
