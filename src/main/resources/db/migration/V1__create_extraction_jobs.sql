
CREATE TABLE extraction_jobs (
                                 id UUID PRIMARY KEY,

                                 document_type VARCHAR(20) NOT NULL,
                                 status VARCHAR(20) NOT NULL,

                                 original_filename VARCHAR(255),
                                 file_hash VARCHAR(64) NOT NULL,
                                 idempotency_key VARCHAR(100) NOT NULL UNIQUE,

                                 retry_count INTEGER NOT NULL DEFAULT 0,

                                 worker_id VARCHAR(100),
                                 last_heartbeat_at TIMESTAMP WITH TIME ZONE,
                                 lease_until TIMESTAMP WITH TIME ZONE,

                                 next_retry_at TIMESTAMP WITH TIME ZONE,

                                 error_code VARCHAR(100),

                                 created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT chk_extraction_job_document_type
                                     CHECK (document_type IN ('PAN', 'AADHAAR')),

                                 CONSTRAINT chk_extraction_job_status
                                     CHECK (status IN ('QUEUED', 'PROCESSING', 'COMPLETED', 'PARTIAL', 'FAILED')),

                                 CONSTRAINT chk_extraction_job_retry_count
                                     CHECK (retry_count >= 0)
);

CREATE INDEX idx_extraction_jobs_status_created
    ON extraction_jobs (status, created_at);

CREATE INDEX idx_extraction_jobs_lease
    ON extraction_jobs (lease_until)
    WHERE status = 'PROCESSING';
