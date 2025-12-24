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
    name = "fee_plan",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_school_fee_plan",
            columnNames = {"school_id", "plan_code"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeePlanEntity extends BaseAuditEntity {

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
     * Example: ANNUAL, QUARTERLY, MONTHLY
     */
    @Column(name = "plan_code", nullable = false, length = 20)
    private String planCode;

    /**
     * Human readable name
     * Example: Annual Fee Plan
     */
    @Column(name = "plan_name", nullable = false, length = 50)
    private String planName;

    /**
     * Number of installments
     * Example:
     * Annual → 1
     * Quarterly → 4
     * Monthly → 12
     */
    @Column(name = "installments", nullable = false)
    private Integer installments;

    /**
     * Lifecycle status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecordStatus status;
}
