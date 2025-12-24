package com.school_admin_config_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.school_admin_config_service.entity.FeePlanEntity;
import com.school_admin_config_service.enums.RecordStatus;

@Repository
public interface FeePlanRepository extends JpaRepository<FeePlanEntity, Long> {

    /**
     * Fetch a fee plan using business keys
     * Used for duplicate checks and updates
     */
    Optional<FeePlanEntity> findBySchoolIdAndPlanCode(
            String schoolId,
            String planCode
    );

    /**
     * Fetch all fee plans for a school
     */
    List<FeePlanEntity> findBySchoolId(String schoolId);

    /**
     * Fetch all ACTIVE fee plans for a school
     * Used by Student Admission / Fees services
     */
    List<FeePlanEntity> findBySchoolIdAndStatus(
            String schoolId,
            RecordStatus status
    );
}
