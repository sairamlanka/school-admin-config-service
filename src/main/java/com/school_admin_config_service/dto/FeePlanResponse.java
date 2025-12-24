package com.school_admin_config_service.dto;


import java.time.LocalDateTime;

import com.school_admin_config_service.enums.RecordStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeePlanResponse {

    private Long id;

    private String schoolId;

    private String planCode;

    private String planName;

    private Integer installments;

    private RecordStatus status;

    /**
     * Audit fields
     */
    private LocalDateTime createdAt;
    private String createdBy;

    private LocalDateTime updatedAt;
    private String updatedBy;
}
