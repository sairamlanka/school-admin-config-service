package com.school_admin_config_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubjectRequest {

    @NotBlank(message = "SchoolId is mandatory")
    @Size(min = 8, max = 8, message = "SchoolId must be exactly 8 characters")
    private String schoolId;

    @NotBlank(message = "ClassId is mandatory")
    @Size(min = 8, max = 8, message = "ClassId must be exactly 8 characters")
    private String classId;

    /**
     * Human-readable subject name
     * Examples: Maths, Science, English
     */
    @NotBlank(message = "Subject name is mandatory")
    @Size(max = 20, message = "Subject name must not exceed 20 characters")
    private String subjectName;
}
