package com.school_admin_config_service.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExamClassRequest {

    @NotBlank(message = "SchoolId is mandatory")
    @Size(min = 8, max = 8, message = "SchoolId must be exactly 8 characters")
    private String schoolId;

    @NotBlank(message = "ExamId is mandatory")
    private String examId;

    /**
     * List of classIds to be assigned to exam
     */
    @NotEmpty(message = "At least one classId must be provided")
    private List<String> classIds;
}
