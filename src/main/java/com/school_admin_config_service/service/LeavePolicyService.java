package com.school_admin_config_service.service;

import java.util.List;

import com.school_admin_config_service.dto.LeavePolicyRequest;
import com.school_admin_config_service.dto.LeavePolicyResponse;

public interface LeavePolicyService {

    /**
     * Create a new leave policy for a school
     */
    LeavePolicyResponse create(LeavePolicyRequest request);

    /**
     * Get a leave policy using business keys
     */
    LeavePolicyResponse getBySchoolAndLeaveCode(
            String schoolId,
            String leaveCode
    );

    /**
     * Get all ACTIVE leave policies for a school
     * Used by Leave / Attendance services
     */
    List<LeavePolicyResponse> getAllBySchool(String schoolId);

    /**
     * Update leave policy details
     * (Only allowed if policy is ACTIVE)
     */
    LeavePolicyResponse update(
            String schoolId,
            String leaveCode,
            LeavePolicyRequest request
    );

    /**
     * Soft delete a leave policy
     * status → INACTIVE
     */
    String delete(
            String schoolId,
            String leaveCode
    );

    /**
     * Change status of a leave policy
     * ACTIVE ↔ INACTIVE
     */
    String changeStatus(
            String schoolId,
            String leaveCode
    );
}
