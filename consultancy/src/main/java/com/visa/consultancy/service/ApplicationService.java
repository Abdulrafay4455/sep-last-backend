package com.visa.consultancy.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.visa.consultancy.exception.BusinessRuleException;
import com.visa.consultancy.model.dto.ApplicationRequest;
import com.visa.consultancy.model.entity.VisaApplicant;
import com.visa.consultancy.model.entity.VisaApplication;
import com.visa.consultancy.model.entity.VisaConsultant;
import com.visa.consultancy.repository.ApplicantRepository;
import com.visa.consultancy.repository.ApplicationRepository;
import com.visa.consultancy.repository.ConsultantRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicantRepository applicantRepository;
    private final ConsultantRepository consultantRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            ApplicantRepository applicantRepository,
            ConsultantRepository consultantRepository) {
        this.applicationRepository = applicationRepository;
        this.applicantRepository = applicantRepository;
        this.consultantRepository = consultantRepository;
    }

    // ================= CREATE =================
    public VisaApplication createApplication(ApplicationRequest request) {

        VisaApplicant applicant = applicantRepository.findById(request.getApplicantId())
                .orElseThrow(() -> new BusinessRuleException(
                "Applicant not found", HttpStatus.NOT_FOUND));

        VisaConsultant consultant = null;
        if (request.getConsultantId() != null) {
            consultant = consultantRepository.findById(request.getConsultantId())
                    .orElseThrow(() -> new BusinessRuleException(
                    "Consultant not found", HttpStatus.NOT_FOUND));
        }

        VisaApplication application = new VisaApplication();
        application.setApplicant(applicant);
        application.setConsultant(consultant);
        application.setVisaType(request.getVisaType());
        // status defaults to DRAFT (entity-level)

        return applicationRepository.save(application);
    }

    // ================= READ =================
    public VisaApplication getApplication(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessRuleException(
                "Application not found", HttpStatus.NOT_FOUND));
    }

    public List<VisaApplication> getApplicationsByApplicant(Long applicantId) {
        return applicationRepository.findByApplicant_ApplicantId(applicantId);
    }

    public List<VisaApplication> getApplicationsByConsultant(Long consultantId) {
        return applicationRepository.findByConsultant_ConsultantId(consultantId);
    }

    // ================= UPDATE (NON-STATUS) =================
    public VisaApplication updateApplication(Long applicationId, ApplicationRequest request) {

        VisaApplication application = getApplication(applicationId);

        if (request.getConsultantId() != null) {
            VisaConsultant consultant = consultantRepository.findById(request.getConsultantId())
                    .orElseThrow(() -> new BusinessRuleException(
                    "Consultant not found", HttpStatus.NOT_FOUND));
            application.setConsultant(consultant);
        }

        if (request.getVisaType() != null && !request.getVisaType().isBlank()) {
            application.setVisaType(request.getVisaType());
        }

        return applicationRepository.save(application);
    }

    // ================= STATUS TRANSITIONS =================
    // DRAFT → SUBMITTED
    public VisaApplication submitApplication(Long applicationId) {

        VisaApplication application = getApplication(applicationId);

        if (application.getStatus() != VisaApplication.ApplicationStatus.DRAFT) {
            throw new BusinessRuleException(
                    "Only DRAFT applications can be submitted",
                    HttpStatus.BAD_REQUEST);
        }

        if (Boolean.FALSE.equals(application.getIsDocumentFileReady())) {
            throw new BusinessRuleException(
                    "All required documents must be uploaded before submission",
                    HttpStatus.BAD_REQUEST);
        }

        application.setStatus(VisaApplication.ApplicationStatus.SUBMITTED);
        return applicationRepository.save(application);
    }

    // SUBMITTED → UNDER_REVIEW
    public VisaApplication markUnderReview(Long applicationId) {

        VisaApplication application = getApplication(applicationId);

        if (application.getStatus() != VisaApplication.ApplicationStatus.SUBMITTED) {
            throw new BusinessRuleException(
                    "Application must be SUBMITTED before review",
                    HttpStatus.BAD_REQUEST);
        }

        application.setStatus(VisaApplication.ApplicationStatus.UNDER_REVIEW);
        return applicationRepository.save(application);
    }

    // UNDER_REVIEW → DOCUMENT_VERIFICATION
    public VisaApplication markDocumentVerification(Long applicationId) {

        VisaApplication application = getApplication(applicationId);

        if (application.getStatus() != VisaApplication.ApplicationStatus.UNDER_REVIEW) {
            throw new BusinessRuleException(
                    "Application must be UNDER_REVIEW for document verification",
                    HttpStatus.BAD_REQUEST);
        }

        application.setStatus(VisaApplication.ApplicationStatus.DOCUMENT_VERIFICATION);
        return applicationRepository.save(application);
    }

    // ANY → PAYMENT_PENDING
    public VisaApplication markPaymentPending(Long applicationId) {

        VisaApplication application = getApplication(applicationId);
        application.setStatus(VisaApplication.ApplicationStatus.PAYMENT_PENDING);

        return applicationRepository.save(application);
    }

    // ANY → CLOSED
    public VisaApplication closeApplication(Long applicationId) {

        VisaApplication application = getApplication(applicationId);

        application.setStatus(VisaApplication.ApplicationStatus.CLOSED);

        return applicationRepository.save(application);
    }

}
