package com.school_admin_config_service.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.school_admin_config_service.entity.ExamClassEntity;
import com.school_admin_config_service.enums.RecordStatus;


@Repository
public interface ExamClassRepository extends JpaRepository<ExamClassEntity, Long> {

    /**
     * Fetch a specific exam-class mapping
     * Used for duplicate checks and updates
     */
    Optional<ExamClassEntity> findBySchoolIdAndExamIdAndClassId(
            String schoolId,
            String examId,
            String classId
    );

    /**
     * Fetch all class mappings for an exam
     */
    List<ExamClassEntity> findBySchoolIdAndExamId(
            String schoolId,
            String examId
    );

    /**
     * Fetch all ACTIVE class mappings for an exam
     */
    List<ExamClassEntity> findBySchoolIdAndExamIdAndStatus(
            String schoolId,
            String examId,
            RecordStatus status
    );

    /**
     * Fetch all exams assigned to a class
     * (useful later for marks & reports)
     */
    List<ExamClassEntity> findBySchoolIdAndClassId(
            String schoolId,
            String classId
    );

    /**
     * Fetch all ACTIVE exams assigned to a class
     */
    List<ExamClassEntity> findBySchoolIdAndClassIdAndStatus(
            String schoolId,
            String classId,
            RecordStatus status
    );
}
