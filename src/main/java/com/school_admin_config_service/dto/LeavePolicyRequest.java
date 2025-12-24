package com.school_admin_config_service.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeavePolicyRequest {

    @NotBlank(message = "SchoolId is mandatory")
    @Size(min = 8, max = 8, message = "SchoolId must be exactly 8 characters")
    private String schoolId;

    /**
     * Human readable leave name
     * Example: Sick Leave
     */
    @NotBlank(message = "Leave name is mandatory")
    @Size(max = 50, message = "Leave name must not exceed 50 characters")
    private String leaveName;

    /**
     * Annual leave limit
     */
    @NotNull(message = "Annual limit is mandatory")
    @Min(value = 1, message = "Annual limit must be at least 1")
    private Integer annualLimit;
}
