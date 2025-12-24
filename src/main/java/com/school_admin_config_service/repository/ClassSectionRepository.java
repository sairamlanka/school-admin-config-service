package com.school_admin_config_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.school_admin_config_service.entity.ClassSectionEntity;
import com.school_admin_config_service.enums.RecordStatus;

@Repository
public interface ClassSectionRepository
        extends JpaRepository<ClassSectionEntity, Long> {

    /**
     * Find a specific class-section using business keys
     * schoolId + classId + section
     */
    Optional<ClassSectionEntity> findBySchoolIdAndClassNameAndSection(
            String schoolId,
            String classId,
            String section
    );

    /**
     * Check duplicate class-section
     */
    boolean existsBySchoolIdAndClassIdAndSection(
            String schoolId,
            String classId,
            String section
    );

    /**
     * Fetch all sections of a class in a school
     * Example: 1-A, 1-B, 1-C
     */
    List<ClassSectionEntity> findBySchoolIdAndClassId(
            String schoolId,
            String classId
    );

    /**
     * Fetch all ACTIVE sections of a class
     */
    List<ClassSectionEntity> findBySchoolIdAndClassIdAndStatus(
            String schoolId,
            String classId,
            RecordStatus status
    );

    /**
     * Fetch all class-sections of a school
     */
    List<ClassSectionEntity> findBySchoolId(String schoolId);

    /**
     * Fetch only ACTIVE class-sections of a school
     */
    List<ClassSectionEntity> findBySchoolIdAndStatus(
            String schoolId,
            RecordStatus status
    );

    /**
     * Check duplicate based on human-readable name
     * Prevents creating same className + section twice
     */
    boolean existsBySchoolIdAndClassNameAndSection(
            String schoolId,
            String className,
            String section
    );
    
}
