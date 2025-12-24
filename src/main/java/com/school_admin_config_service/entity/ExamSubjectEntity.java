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
    name = "exam_subject",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_school_exam_class_subject",
            columnNames = {
                "school_id",
                "exam_id",
                "class_id",
                "subject_id"
            }
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamSubjectEntity extends BaseAuditEntity {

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
     * Exam identifier
     * Example: VNK-QUA
     */
    @Column(name = "exam_id", nullable = false, length = 12)
    private String examId;

    /**
     * Class identifier
     * Example: VNK0001A
     */
    @Column(name = "class_id", nullable = false, length = 8)
    private String classId;

    /**
     * Subject identifier
     * Example: 01AMAT
     */
    @Column(name = "subject_id", nullable = false, length = 7)
    private String subjectId;

    /**
     * Maximum marks for this subject in this exam
     */
    @Column(name = "max_marks", nullable = false)
    private Integer maxMarks;

    /**
     * Lifecycle status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RecordStatus status;
}
