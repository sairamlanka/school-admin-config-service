package com.school_admin_config_service.entity;


import com.school_admin_config_service.enums.RecordStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "leave_policy",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_school_leave_type",
            columnNames = {"school_id", "leave_code"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeavePolicyEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tenant identifier
     */
    @Column(name = "school_id", nullable = false, length = 8)
    private String schoolId;

    /**
     * System code
     * Example: SCH-SICK, SCH-CAS
     */
    @Column(name = "leave_code", nullable = false, length = 10)
    private String leaveCode;

    /**
     * Human readable name
     * Example: Sick Leave
     */
    @Column(name = "leave_name", nullable = false, length = 50)
    private String leaveName;

    /**
     * Annual leave limit
     */
    @Column(name = "annual_limit", nullable = false)
    private Integer annualLimit;

    /**
     * Lifecycle status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecordStatus status;
}
