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
    name = "document_type",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_school_document_name",
            columnNames = {"school_id", "document_name"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentTypeEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tenant identifier
     */
    @Column(name = "school_id", nullable = false, length = 8)
    private String schoolId;
    
    /**
     * System-generated immutable identifier
     * Example: SCH-AAD
     */
    @Column(name = "document_id", nullable = false, length = 7, updatable = false)
    private String documentId;

    /**
     * Document name
     * Example: Aadhaar, PAN, Transfer Certificate
     */
    @Column(name = "document_name", nullable = false, length = 50)
    private String documentName;

    /**
     * Who must submit the document
     * STUDENT / TEACHER / BOTH
     *
     * Mandatory field – policy must be explicit
     */
    @Column(name = "applicable_for", nullable = false, length = 20)
    private String applicableFor;

    /**
     * Whether document is mandatory
     * TRUE  → Mandatory
     * FALSE → Optional
     *
     * Mandatory field – no ambiguity
     */
    @Column(name = "is_mandatory", nullable = false)
    private Boolean mandatory;

    /**
     * Lifecycle status
     * ACTIVE / INACTIVE
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecordStatus status;
}
