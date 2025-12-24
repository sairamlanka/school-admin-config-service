package com.school_admin_config_service.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExamRequest {

    @NotBlank(message = "SchoolId is mandatory")
    @Size(min = 8, max = 8, message = "SchoolId must be exactly 8 characters")
    private String schoolId;

    /**
     * Human-readable exam name
     * Example: Quarterly Exam, Half-Yearly Exam
     */
    @NotBlank(message = "Exam name is mandatory")
    @Size(max = 50, message = "Exam name must not exceed 50 characters")
    private String examName;

    /**
     * Academic year
     * Example: 2024-2025
     */
    @NotBlank(message = "Academic year is mandatory")
    @Size(min = 9, max = 9, message = "Academic year must be in format YYYY-YYYY")
    private String academicYear;

    /**
     * Planned exam start date
     */
    @NotNull(message = "Start date is mandatory")
    private LocalDate startDate;

    /**
     * Planned exam end date
     */
    @NotNull(message = "End date is mandatory")
    private LocalDate endDate;
}
