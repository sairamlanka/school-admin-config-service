package com.school_admin_config_service.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentTypeRequest {

    @NotBlank(message = "SchoolId is mandatory")
    @Size(min = 8, max = 8, message = "SchoolId must be exactly 8 characters")
    private String schoolId;

    /**
     * Document name
     * Example: Aadhaar, PAN, Transfer Certificate
     */
    @NotBlank(message = "Document name is mandatory")
    @Size(max = 50, message = "Document name must not exceed 50 characters")
    private String documentName;

    /**
     * Who must submit the document
     * Allowed values:
     * STUDENT / TEACHER / BOTH
     */
    @NotBlank(message = "ApplicableFor is mandatory")
    @Size(max = 20, message = "ApplicableFor must not exceed 20 characters")
    private String applicableFor;

    /**
     * Is document mandatory?
     * TRUE → Mandatory
     * FALSE → Optional
     */
    @NotNull(message = "Mandatory flag is required")
    private Boolean mandatory;
}
