package com.school_admin_config_service.dto;

import java.time.LocalDateTime;

import com.school_admin_config_service.enums.RecordStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentTypeResponse {

    private Long id;

    private String schoolId;

    private String documentId;
    
    private String documentName;

    private String applicableFor;

    private Boolean mandatory;

    private RecordStatus status;

    /**
     * Audit fields
     */
    private LocalDateTime createdAt;
    private String createdBy;

    private LocalDateTime updatedAt;
    private String updatedBy;
}
