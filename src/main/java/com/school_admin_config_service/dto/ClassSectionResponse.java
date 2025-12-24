package com.school_admin_config_service.dto;

import java.time.LocalDateTime;

import com.school_admin_config_service.enums.RecordStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassSectionResponse {

    /**
     * Internal DB id
     * (can be hidden from UI later if required)
     */
    private Long id;

    private String schoolId;

    /**
     * System/business identifier
     */
    private String classId;

    /**
     * Human readable class name
     */
    private String className;

    /**
     * Section name
     */
    private String section;

    /**
     * Lifecycle status
     */
    private RecordStatus status;

    /**
     * Audit fields
     */
    private LocalDateTime createdAt;
    private String createdBy;

    private LocalDateTime updatedAt;
    private String updatedBy;
}
