package com.lincpay.ocr.service;

import com.lincpay.ocr.dto.JobCreationResult;
import com.lincpay.ocr.entity.ExtractionJob;
import com.lincpay.ocr.repository.ExtractionJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class DocumentExtractionService {
    private final ExtractionJobRepository extractionJobRepository;

    @Transactional
    public JobCreationResult createJob(
            String documentType,
            String originalFileName,
            String fileHash,
            String idempotencyKey
    ){
        var existingJob = extractionJobRepository.findByIdempotencyKey(idempotencyKey);

        if(existingJob.isPresent()){
            ExtractionJob job = existingJob.get();
            if(!job.getFileHash().equals(fileHash)){
                throw new IllegalArgumentException("Idempotency key already used with a different file.");
            }
            return new JobCreationResult(job, false);
        }
        ExtractionJob job = new ExtractionJob();
        job.setDocumentType(documentType);
        job.setStatus("QUEUED");
        job.setOriginalFilename(originalFileName);
        job.setFileHash(fileHash);
        job.setIdempotencyKey(idempotencyKey);
        job.setRetryCount(0);
        OffsetDateTime now = OffsetDateTime.now();
        job.setCreatedAt(now);
        job.setUpdatedAt(now);

        ExtractionJob savedJob = extractionJobRepository.save(job);

        return new JobCreationResult(savedJob, true);
    }
}
