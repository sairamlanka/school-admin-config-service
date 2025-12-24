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
    name = "subject",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_school_class_subject",
            columnNames = {"school_id", "class_id", "subject_name"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubjectEntity extends BaseAuditEntity {

    /**
     * Internal DB primary key
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tenant identifier
     */
    @Column(name = "school_id", nullable = false, length = 8)
    private String schoolId;

    /**
     * Parent class identifier
     */
    @Column(name = "class_id", nullable = false, length = 8)
    private String classId;

    /**
     * System-generated subject identifier
     * Example: 01AMAT
     */
    @Column(name = "subject_id", nullable = false, length = 7)
    private String subjectId;

    /**
     * Human-readable subject name
     * Example: Maths, Science
     */
    @Column(name = "subject_name", nullable = false, length = 20)
    private String subjectName;

    /**
     * Lifecycle control
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecordStatus status;
}
