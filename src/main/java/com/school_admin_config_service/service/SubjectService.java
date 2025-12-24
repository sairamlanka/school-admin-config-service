package com.school_admin_config_service.service;

import java.util.List;

import com.school_admin_config_service.dto.SubjectRequest;
import com.school_admin_config_service.dto.SubjectResponse;


public interface SubjectService {

    /**
     * Create a new Subject under a Class
     * Example: Maths, Science
     */
    SubjectResponse create(SubjectRequest request);

    /**
     * Get a specific Subject using business keys
     */
    SubjectResponse getBySchoolClassAndSubjectId(
            String schoolId,
            String classId,
            String subjectId
    );

    /**
     * Get all ACTIVE subjects for a given class
     */
    List<SubjectResponse> getAllByClass(
            String schoolId,
            String classId
    );

    /**
     * Get all ACTIVE subjects for a school
     */
    List<SubjectResponse> getAllBySchool(String schoolId);

    /**
     * Update an existing Subject
     * (Only allowed if Subject & Class are ACTIVE)
     */
    SubjectResponse update(
            String schoolId,
            String classId,
            String subjectId,
            SubjectRequest request
    );

    /**
     * Soft delete a Subject
     * status → INACTIVE
     */
    String delete(
            String schoolId,
            String classId,
            String subjectId
    );
}
