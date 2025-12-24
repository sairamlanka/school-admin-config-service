package com.school_admin_config_service.dto;

import java.time.LocalDateTime;


import com.school_admin_config_service.enums.RecordStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExamSubjectResponse {

    private Long id;

    private String schoolId;

    private String examId;

    private String classId;

    private String subjectId;

    private Integer maxMarks;

    private RecordStatus status;

    /**
     * Audit fields
     */
    private LocalDateTime createdAt;
    private String createdBy;

    private LocalDateTime updatedAt;
    private String updatedBy;
}
