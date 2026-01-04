package com.visa.consultancy.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplicationRequest {

    @NotNull
    private Long applicantId;

    @NotNull
    private Long consultantId;

    @NotBlank
    private String visaType;
}
