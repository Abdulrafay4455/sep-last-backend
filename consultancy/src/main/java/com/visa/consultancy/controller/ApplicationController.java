package com.visa.consultancy.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.visa.consultancy.model.dto.ApplicationRequest;
import com.visa.consultancy.model.entity.VisaApplication;
import com.visa.consultancy.service.ApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/applications")
@CrossOrigin(origins = "http://localhost:8080")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // CREATE → DRAFT
    @PostMapping
    public ResponseEntity<VisaApplication> createApplication(
            @Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(applicationService.createApplication(request));
    }

    // UPDATE (only non-status fields)
    @PutMapping("/update/{applicationId}")
    public ResponseEntity<VisaApplication> updateApplication(
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.ok(
                applicationService.updateApplication(applicationId, request));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<VisaApplication> getApplication(
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(
                applicationService.getApplication(applicationId));
    }

    @GetMapping("/applicant/{id}")
    public ResponseEntity<List<VisaApplication>> getApplicationsByApplicant(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                applicationService.getApplicationsByApplicant(id));
    }

    @GetMapping("/consultant/{id}")
    public ResponseEntity<List<VisaApplication>> getApplicationsByConsultant(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                applicationService.getApplicationsByConsultant(id));
    }

    // -------- STATUS TRANSITIONS --------
    // DRAFT → SUBMITTED
    @PostMapping("/{applicationId}/submit")
    public ResponseEntity<VisaApplication> submitApplication(
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(
                applicationService.submitApplication(applicationId));
    }

    // SUBMITTED → UNDER_REVIEW
    @PostMapping("/{applicationId}/review")
    public ResponseEntity<VisaApplication> markUnderReview(
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(
                applicationService.markUnderReview(applicationId));
    }

    // UNDER_REVIEW → DOCUMENT_VERIFICATION
    @PostMapping("/{applicationId}/verify-documents")
    public ResponseEntity<VisaApplication> verifyDocuments(
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(
                applicationService.markDocumentVerification(applicationId));
    }

    // ANY → PAYMENT_PENDING
    @PostMapping("/{applicationId}/payment-pending")
    public ResponseEntity<VisaApplication> markPaymentPending(
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(
                applicationService.markPaymentPending(applicationId));
    }

    // ANY → CLOSED
    @PostMapping("/{applicationId}/close")
    public ResponseEntity<VisaApplication> closeApplication(
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(
                applicationService.closeApplication(applicationId));
    }
}
