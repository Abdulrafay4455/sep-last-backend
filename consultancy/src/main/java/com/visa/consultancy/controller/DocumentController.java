package com.visa.consultancy.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.visa.consultancy.model.entity.DocumentLineItem;
import com.visa.consultancy.service.DocumentService;

@RestController
@RequestMapping("/applications/{id}/documents")
@CrossOrigin(origins = "http://localhost:8080")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    // ================= Upload a document =================
    @PostMapping("/upload")
    public ResponseEntity<DocumentLineItem> uploadDocument(
            @PathVariable Long id,
            @RequestParam("documentId") Long documentId,
            @RequestParam(value = "notes", required = false) String notes,
            @RequestParam("file") MultipartFile file) {

        DocumentLineItem lineItem = documentService.addDocumentToApplication(id, documentId, notes, file);
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(lineItem);
    }

    // ================= Get all documents for an application =================
    @GetMapping
    public ResponseEntity<List<DocumentLineItem>> getDocuments(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.getDocumentsByApplication(id));
    }

    // ================= Get a single document line item =================
    @GetMapping("/{lineItemId}")
    public ResponseEntity<DocumentLineItem> getDocument(@PathVariable Long lineItemId) {
        return ResponseEntity.ok(documentService.getDocumentLineItem(lineItemId));
    }
}
