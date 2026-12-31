package com.lincpay.ocr.controller;

import com.lincpay.ocr.dto.JobCreationResult;
import com.lincpay.ocr.service.DocumentExtractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@RestController
@RequiredArgsConstructor
public class DocumentExtractionController {

    private final DocumentExtractionService documentExtractionService;

    @GetMapping("/test")
    public String test(){
        return "OCR service is running";
    }


    @PostMapping("/api/v1/documents/extractions")
    public ResponseEntity<String> createExtractionJob(
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") String documentType,
            @RequestHeader("Idempotency-Key")String idempotencyKey
            )throws NoSuchAlgorithmException, IOException {
        if(file.isEmpty()){
            throw new IllegalArgumentException("Uploaded file is empty");
        }
        if(file.getSize() > 5 * 1024 * 1024){
            throw new IllegalArgumentException("File size exceeds 5 MB limit");
        }
        String fileName = file.getOriginalFilename();
        if(fileName == null || !(fileName.toLowerCase().endsWith(".pdf") ||
                fileName.toLowerCase().endsWith(".jpg") ||
                fileName.toLowerCase().endsWith(".jpeg") ||
                fileName.toLowerCase().endsWith(".png"))){
            throw new IllegalArgumentException("Unsupported file format");
        }
        if (documentType == null ||
                !(documentType.equalsIgnoreCase("PAN")
                        || documentType.equalsIgnoreCase("AADHAAR"))) {

            throw new IllegalArgumentException("Invalid document type");
        }
        documentType = documentType.toUpperCase();
        String fileHash = calculateFileHash(file);
        JobCreationResult result = documentExtractionService.createJob(
                documentType,
                file.getOriginalFilename(),
                fileHash,
                idempotencyKey
        );
        if (result.created()) {
            return ResponseEntity
                    .status(HttpStatus.ACCEPTED)
                    .body("Job ID: " + result.job().getId()
                            + ", Status: " + result.job().getStatus());
        }

        return ResponseEntity
                .ok("Job ID: " + result.job().getId()
                        + ", Status: " + result.job().getStatus());
    }

    public String calculateFileHash(MultipartFile file)
    throws NoSuchAlgorithmException, IOException  {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(file.getBytes());
        return HexFormat.of().formatHex(hashBytes);
    }
}
