package com.school_admin_config_service.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.school_admin_config_service.enums.RecordStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExamResponse {

    /**
     * Internal DB id
     */
    private Long id;

    private String schoolId;

    /**
     * System-generated exam identifier
     * Example: EXM2025QTR
     */
    private String examId;

    /**
     * Human-readable exam name
     */
    private String examName;

    /**
     * Academic year
     * Example: 2024-2025
     */
    private String academicYear;

    /**
     * Planned dates
     */
    private LocalDate startDate;
    private LocalDate endDate;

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
