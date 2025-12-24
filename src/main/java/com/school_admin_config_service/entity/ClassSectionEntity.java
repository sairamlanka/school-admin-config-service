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
    name = "class_section",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_school_class_section",
            columnNames = {"school_id", "class_id", "section"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassSectionEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tenant identifier
    @Column(name = "school_id", nullable = false, length = 8)
    private String schoolId;

    // System/business identifier (CLS00001)
    @Column(name = "class_id", unique = true, nullable = false, length = 8)
    private String classId;

    // Human-readable class name (1, LKG, UKG)
    @Column(name = "class_name", nullable = false, length = 10)
    private String className;

    // Section (A, B, C)
    @Column(name = "section", nullable = false, length = 1)
    private String section;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecordStatus status;
}
