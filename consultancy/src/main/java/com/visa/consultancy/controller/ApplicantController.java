package com.visa.consultancy.controller;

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

import com.visa.consultancy.model.dto.ApplicantRequest;
import com.visa.consultancy.model.entity.VisaApplicant;
import com.visa.consultancy.service.ApplicantService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/applicants")
@CrossOrigin
public class ApplicantController {

    private final ApplicantService applicantService;

    public ApplicantController(ApplicantService applicantService) {
        this.applicantService = applicantService;
    }

    @PostMapping
    public ResponseEntity<VisaApplicant> createApplicant(@Valid @RequestBody ApplicantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicantService.createApplicant(request));
    }

    @GetMapping("/{applicantId}")
    public ResponseEntity<VisaApplicant> getApplicant(@PathVariable Long applicantId) {
        return ResponseEntity.ok(applicantService.getApplicant(applicantId));
    }

    @PutMapping("/{applicantId}")
    public ResponseEntity<VisaApplicant> updateApplicant(@PathVariable Long applicantId,
            @Valid @RequestBody ApplicantRequest request) {
        return ResponseEntity.ok(applicantService.updateApplicant(applicantId, request));
    }
}
