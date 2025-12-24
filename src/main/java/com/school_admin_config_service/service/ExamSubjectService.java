package com.school_admin_config_service.service;

import java.util.List;

import com.school_admin_config_service.dto.ExamSubjectRequest;
import com.school_admin_config_service.dto.ExamSubjectResponse;


public interface ExamSubjectService {

    /**
     * Assign subjects with max marks to an exam & class
     * Bulk operation
     */
    List<ExamSubjectResponse> assignSubjectsToExam(
            ExamSubjectRequest request
    );

    /**
     * Get all ACTIVE subjects for an exam & class
     */
    List<ExamSubjectResponse> getSubjectsByExamAndClass(
            String schoolId,
            String examId,
            String classId
    );

    /**
     * Update max marks for a subject in an exam & class
     */
    ExamSubjectResponse updateMaxMarks(
            String schoolId,
            String examId,
            String classId,
            String subjectId,
            Integer maxMarks
    );

    /**
     * Change status of an exam-subject mapping
     * ACTIVE ↔ INACTIVE
     */
    String changeStatus(
            String schoolId,
            String examId,
            String classId,
            String subjectId
    );
}
