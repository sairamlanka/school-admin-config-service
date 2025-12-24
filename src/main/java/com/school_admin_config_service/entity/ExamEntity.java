package com.school_admin_config_service.entity;

import java.time.LocalDate;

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
    name = "exam",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_school_exam_academic_year",
            columnNames = {"school_id", "exam_name", "academic_year"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tenant identifier
     */
    @Column(name = "school_id", nullable = false, length = 8)
    private String schoolId;

    /**
     * System-generated exam identifier
     * Example: EXM2025QTR
     */
    @Column(name = "exam_id", nullable = false, length = 12)
    private String examId;

    /**
     * Human-readable exam name
     * Example: Quarterly Exam
     */
    @Column(name = "exam_name", nullable = false, length = 50)
    private String examName;

    /**
     * Academic year
     * Example: 2024-2025
     */
    @Column(name = "academic_year", nullable = false, length = 9)
    private String academicYear;

    /**
     * Planned start date
     */
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /**
     * Planned end date
     */
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /**
     * Lifecycle status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecordStatus status;
}
