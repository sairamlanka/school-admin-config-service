package com.school_admin_config_service.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExamSubjectRequest {

    @NotBlank(message = "SchoolId is mandatory")
    @Size(min = 8, max = 8, message = "SchoolId must be exactly 8 characters")
    private String schoolId;

    @NotBlank(message = "ExamId is mandatory")
    private String examId;

    @NotBlank(message = "ClassId is mandatory")
    private String classId;

    /**
     * Subjects to be assigned with max marks
     */
    @NotEmpty(message = "At least one subject must be provided")
    private List<SubjectMaxMarks> subjects;

    // ================= INNER DTO =================

    @Getter
    @Setter
    public static class SubjectMaxMarks {

        @NotBlank(message = "SubjectId is mandatory")
        private String subjectId;

        @NotNull(message = "Max marks is mandatory")
        @Min(value = 1, message = "Max marks must be greater than 0")
        private Integer maxMarks;
    }
}
