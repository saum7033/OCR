package com.lincpay.ocr.repository;

import com.lincpay.ocr.entity.ExtractionJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ExtractionJobRepository extends JpaRepository<ExtractionJob, UUID> {

    Optional<ExtractionJob> findByIdempotencyKey(String idempotencyKey);
}
