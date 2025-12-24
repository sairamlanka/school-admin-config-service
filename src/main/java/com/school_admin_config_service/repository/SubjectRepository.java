package com.school_admin_config_service.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.school_admin_config_service.entity.SubjectEntity;
import com.school_admin_config_service.enums.RecordStatus;

@Repository
public interface SubjectRepository extends JpaRepository<SubjectEntity, Long> {

    /**
     * Fetch a subject using business keys
     * schoolId + classId + subjectId
     */
    Optional<SubjectEntity> findBySchoolIdAndClassIdAndSubjectId(
            String schoolId,
            String classId,
            String subjectId
    );

    /**
     * Fetch subject by human-readable name
     * Used for duplicate prevention
     */
    Optional<SubjectEntity> findBySchoolIdAndClassIdAndSubjectName(
            String schoolId,
            String classId,
            String subjectName
    );

    /**
     * Check existence by subjectId (status-aware in service)
     */
    boolean existsBySchoolIdAndClassIdAndSubjectId(
            String schoolId,
            String classId,
            String subjectId
    );

    /**
     * Fetch all subjects of a class
     */
    List<SubjectEntity> findBySchoolIdAndClassId(
            String schoolId,
            String classId
    );

    /**
     * Fetch all ACTIVE subjects of a class
     */
    List<SubjectEntity> findBySchoolIdAndClassIdAndStatus(
            String schoolId,
            String classId,
            RecordStatus status
    );

    /**
     * Fetch all subjects of a school
     */
    List<SubjectEntity> findBySchoolId(String schoolId);

    /**
     * Fetch all ACTIVE subjects of a school
     */
    List<SubjectEntity> findBySchoolIdAndStatus(
            String schoolId,
            RecordStatus status
    );
    
    Optional<SubjectEntity> findBySchoolIdAndSubjectId(String schoolId, String subjectId);
}
