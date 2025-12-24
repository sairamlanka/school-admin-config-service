package com.school_admin_config_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.school_admin_config_service.entity.LeavePolicyEntity;
import com.school_admin_config_service.enums.RecordStatus;

@Repository
public interface LeavePolicyRepository
        extends JpaRepository<LeavePolicyEntity, Long> {

    /**
     * Fetch a leave policy using business keys
     * Used for duplicate checks and updates
     */
    Optional<LeavePolicyEntity> findBySchoolIdAndLeaveCode(
            String schoolId,
            String leaveCode
    );

    /**
     * Fetch all leave policies for a school
     */
    List<LeavePolicyEntity> findBySchoolId(String schoolId);

    /**
     * Fetch all ACTIVE leave policies for a school
     * Used by Leave / Attendance services
     */
    List<LeavePolicyEntity> findBySchoolIdAndStatus(
            String schoolId,
            RecordStatus status
    );
}
