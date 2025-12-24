package com.school_admin_config_service.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassSectionRequest {

    @NotBlank(message = "SchoolId is mandatory")
    @Size(min = 8, max = 8, message = "SchoolId must be exactly 8 characters")
    private String schoolId;

    /**
     * System/business identifier
     * Example: CLS00001
     */
//    @NotBlank(message = "ClassId is mandatory")
    @Size(min = 8, max = 8, message = "ClassId must be exactly 8 characters")
    private String classId;

    /**
     * Human readable class name
     * Examples: 1, 2, LKG, UKG, KIDS
     */
    @NotBlank(message = "Class name is mandatory")
    @Size(max = 10, message = "Class name must not exceed 10 characters")
    private String className;

    /**
     * Section name
     * Examples: A, B, C
     */
    @NotBlank(message = "Section is mandatory")
    @Size(min = 1, max = 1, message = "Section must be exactly 1 character")
    private String section;
}
