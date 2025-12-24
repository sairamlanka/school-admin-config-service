package com.school_admin_config_service.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeePlanRequest {

    @NotBlank(message = "SchoolId is mandatory")
    @Size(min = 8, max = 8, message = "SchoolId must be exactly 8 characters")
    private String schoolId;

    

    /**
     * Human readable name
     * Example: Annual Fee Plan
     */
    @NotBlank(message = "Plan name is mandatory")
    @Size(max = 50, message = "Plan name must not exceed 50 characters")
    private String planName;

    /**
     * Number of installments
     */
    @NotNull(message = "Installments is mandatory")
    @Min(value = 1, message = "Installments must be at least 1")
    private Integer installments;
}
