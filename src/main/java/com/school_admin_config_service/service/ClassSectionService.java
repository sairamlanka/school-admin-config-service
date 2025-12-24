package com.school_admin_config_service.service;

import java.util.List;

import com.school_admin_config_service.dto.ClassSectionRequest;
import com.school_admin_config_service.dto.ClassSectionResponse;
import com.school_admin_config_service.enums.RecordStatus;


public interface ClassSectionService {

    /**
     * Create a new Class & Section
     * Example: 1-A, LKG-B
     */
    ClassSectionResponse create(ClassSectionRequest request);

    /**
     * Get a specific Class & Section
     * Using business keys
     */
    ClassSectionResponse getBySchoolAndClassAndSection(
            String schoolId,
            String classId,
            String section
    );

    /**
     * Get all ACTIVE class-sections for a school
     */
    List<ClassSectionResponse> getAllBySchool(String schoolId);

    /**
     * Get all ACTIVE sections for a given class
     * Example: 1-A, 1-B
     */
    List<ClassSectionResponse> getAllSectionsByClass(
            String schoolId,
            String classId
    );

    /**
     * Update an existing Class & Section
     */
    ClassSectionResponse update(ClassSectionRequest request);

    /**
     * Soft delete a Class & Section
     * status → INACTIVE
     */
    void delete(String schoolId, String classId);
    
    String changeStatus(String schoolId, String classId, RecordStatus status);

}
