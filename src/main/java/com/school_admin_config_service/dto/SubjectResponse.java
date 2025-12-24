package com.school_admin_config_service.dto;

import java.time.LocalDateTime;

import com.school_admin_config_service.enums.RecordStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubjectResponse {

    /**
     * Internal DB id
     * (can be hidden from UI if required)
     */
    private Long id;

    private String schoolId;

    private String classId;

    /**
     * System-generated subject identifier
     * Example: 01AMAT
     */
    private String subjectId;

    /**
     * Human-readable subject name
     */
    private String subjectName;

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
