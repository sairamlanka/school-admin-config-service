package com.school_admin_config_service.service;

import java.util.List;

import com.school_admin_config_service.dto.ExamRequest;
import com.school_admin_config_service.dto.ExamResponse;
import com.school_admin_config_service.enums.RecordStatus;

public interface ExamService {

    /**
     * Create a planned exam for an academic year
     * Example: Quarterly Exam (2024-2025)
     */
    ExamResponse create(ExamRequest request);

    /**
     * Get a specific exam using business keys
     */
    ExamResponse getBySchoolAndExamId(
            String schoolId,
            String examId
    );

    /**
     * Get all ACTIVE exams for a school
     */
    List<ExamResponse> getAllBySchool(String schoolId);

    /**
     * Get all ACTIVE exams for a school and academic year
     */
    List<ExamResponse> getAllBySchoolAndAcademicYear(
            String schoolId,
            String academicYear
    );

    /**
     * Update exam details
     * (Only allowed if exam is ACTIVE)
     */
    ExamResponse update(
            String schoolId,
            String examId,
            ExamRequest request
    );

    /**
     * Soft delete an exam
     * status → INACTIVE
     */
    String delete(
            String schoolId,
            String examId
    );
    
    String changeStatus(String schoolId, String examId, RecordStatus status);
}
