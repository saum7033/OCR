package com.lincpay.ocr.dto;

import com.lincpay.ocr.entity.ExtractionJob;

public record JobCreationResult(
        ExtractionJob job,
        boolean created
) {
}