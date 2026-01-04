package com.visa.consultancy.model.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class DocumentRequest {

    private Long documentId;      // ID of the document template
    private String notes;         // Optional notes
    private MultipartFile file;   // Actual uploaded file
}
