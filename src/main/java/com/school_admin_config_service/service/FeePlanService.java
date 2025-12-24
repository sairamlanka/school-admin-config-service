package com.school_admin_config_service.service;


import java.util.List;

import com.school_admin_config_service.dto.FeePlanRequest;
import com.school_admin_config_service.dto.FeePlanResponse;

public interface FeePlanService {

    /**
     * Create a new fee plan for a school
     * Example: ANNUAL, QUARTERLY, MONTHLY
     */
    FeePlanResponse create(FeePlanRequest request);

    /**
     * Get a specific fee plan using business keys
     */
    FeePlanResponse getBySchoolAndPlanCode(
            String schoolId,
            String planCode
    );

    /**
     * Get all ACTIVE fee plans for a school
     * Used by Student Admission / Fees services
     */
    List<FeePlanResponse> getAllBySchool(String schoolId);

    /**
     * Update fee plan details
     * (Only allowed if plan is ACTIVE)
     */
    FeePlanResponse update(
            String schoolId,
            String planCode,
            FeePlanRequest request
    );

    /**
     * Soft delete a fee plan
     * status → INACTIVE
     */
    String delete(
            String schoolId,
            String planCode
    );

    /**
     * Change status of a fee plan
     * ACTIVE ↔ INACTIVE
     */
    String changeStatus(
            String schoolId,
            String planCode
    );
}
