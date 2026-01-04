package com.visa.consultancy.service;

import com.visa.consultancy.exception.BusinessRuleException;
import com.visa.consultancy.model.entity.*;
import com.visa.consultancy.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.transaction.Transactional;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DocumentService {

    private final DocumentLineItemRepository lineItemRepository;
    private final DocumentRepository documentRepository;
    private final ApplicationRepository applicationRepository;

    public DocumentService(DocumentLineItemRepository lineItemRepository,
            DocumentRepository documentRepository,
            ApplicationRepository applicationRepository) {
        this.lineItemRepository = lineItemRepository;
        this.documentRepository = documentRepository;
        this.applicationRepository = applicationRepository;
    }

    // ================= Upload document to application =================
    public DocumentLineItem addDocumentToApplication(Long applicationId,
            Long documentId,
            String notes,
            MultipartFile file) {
        VisaApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new BusinessRuleException(
                "Application not found", org.springframework.http.HttpStatus.NOT_FOUND));

        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new BusinessRuleException(
                "Document template not found", org.springframework.http.HttpStatus.NOT_FOUND));

        // Save file locally
        String uploadDir = "uploads/documents/" + applicationId;
        try {
            Files.createDirectories(Paths.get(uploadDir));
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.write(filePath, file.getBytes());

            DocumentLineItem lineItem = new DocumentLineItem();
            lineItem.setApplication(application);
            lineItem.setDocument(document);
            lineItem.setFilePath(filePath.toString()); // store file path in DB
            lineItem.setNotes(notes);
            lineItem.setUploadDate(LocalDateTime.now());

            return lineItemRepository.save(lineItem);

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    // ================= Get documents for an application =================
    public List<DocumentLineItem> getDocumentsByApplication(Long applicationId) {
        return lineItemRepository.findAll().stream()
                .filter(d -> d.getApplication() != null
                && d.getApplication().getApplicationId().equals(applicationId))
                .toList();
    }

    // ================= Get a single document line item =================
    public DocumentLineItem getDocumentLineItem(Long id) {
        return lineItemRepository.findById(id)
                .orElseThrow(() -> new BusinessRuleException(
                "Document line item not found", org.springframework.http.HttpStatus.NOT_FOUND));
    }
}
