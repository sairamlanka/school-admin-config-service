package com.school_admin_config_service.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.school_admin_config_service.entity.ExamSubjectEntity;
import com.school_admin_config_service.enums.RecordStatus;

@Repository
public interface ExamSubjectRepository
        extends JpaRepository<ExamSubjectEntity, Long> {

    /**
     * Fetch a specific exam-subject mapping
     * Used for duplicate checks and updates
     */
    Optional<ExamSubjectEntity> findBySchoolIdAndExamIdAndClassIdAndSubjectId(
            String schoolId,
            String examId,
            String classId,
            String subjectId
    );

    /**
     * Fetch all subjects for an exam & class
     */
    List<ExamSubjectEntity> findBySchoolIdAndExamIdAndClassId(
            String schoolId,
            String examId,
            String classId
    );

    /**
     * Fetch all ACTIVE subjects for an exam & class
     */
    List<ExamSubjectEntity> findBySchoolIdAndExamIdAndClassIdAndStatus(
            String schoolId,
            String examId,
            String classId,
            RecordStatus status
    );

    /**
     * Fetch all exam-subject mappings for a subject
     * (useful for impact analysis & reports)
     */
    List<ExamSubjectEntity> findBySchoolIdAndSubjectId(
            String schoolId,
            String subjectId
    );

    /**
     * Fetch all ACTIVE exam-subject mappings for a subject
     */
    List<ExamSubjectEntity> findBySchoolIdAndSubjectIdAndStatus(
            String schoolId,
            String subjectId,
            RecordStatus status
    );
}
