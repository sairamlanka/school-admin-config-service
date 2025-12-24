package com.school_admin_config_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.school_admin_config_service.entity.ExamEntity;
import com.school_admin_config_service.enums.RecordStatus;

@Repository
public interface ExamRepository extends JpaRepository<ExamEntity, Long> {

    /**
     * Fetch an exam using business keys
     * schoolId + examId
     */
    Optional<ExamEntity> findBySchoolIdAndExamId(
            String schoolId,
            String examId
    );

    /**
     * Fetch exam by human-readable name for a given academic year
     * Used for duplicate prevention
     */
    Optional<ExamEntity> findBySchoolIdAndExamNameAndAcademicYear(
            String schoolId,
            String examName,
            String academicYear
    );

    /**
     * Fetch all exams for a school
     */
    List<ExamEntity> findBySchoolId(String schoolId);

    /**
     * Fetch all ACTIVE exams for a school
     */
    List<ExamEntity> findBySchoolIdAndStatus(
            String schoolId,
            RecordStatus status
    );

    /**
     * Fetch all exams for a school and academic year
     */
    List<ExamEntity> findBySchoolIdAndAcademicYear(
            String schoolId,
            String academicYear
    );

    /**
     * Fetch all ACTIVE exams for a school and academic year
     */
    List<ExamEntity> findBySchoolIdAndAcademicYearAndStatus(
            String schoolId,
            String academicYear,
            RecordStatus status
    );
}
