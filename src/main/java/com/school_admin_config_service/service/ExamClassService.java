package com.school_admin_config_service.service;


import java.util.List;

import com.school_admin_config_service.dto.ExamClassRequest;
import com.school_admin_config_service.dto.ExamClassResponse;

public interface ExamClassService {

    /**
     * Assign multiple classes to an exam
     * Bulk operation
     */
    List<ExamClassResponse> assignClassesToExam(ExamClassRequest request);

    /**
     * Get all ACTIVE classes assigned to an exam
     */
    List<ExamClassResponse> getClassesByExam(
            String schoolId,
            String examId
    );

    /**
     * Get all ACTIVE exams assigned to a class
     */
    List<ExamClassResponse> getExamsByClass(
            String schoolId,
            String classId
    );

    /**
     * Change status of a class for an exam
     * ACTIVE ↔ INACTIVE
     */
    String changeStatus(
            String schoolId,
            String examId,
            String classId
    );
}
