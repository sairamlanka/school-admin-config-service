package com.school_admin_config_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.school_admin_config_service.dto.ExamSubjectRequest;
import com.school_admin_config_service.dto.ExamSubjectResponse;
import com.school_admin_config_service.service.ExamSubjectService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/exam-subjects")
public class ExamSubjectController {

    private final ExamSubjectService examSubjectService;

    public ExamSubjectController(ExamSubjectService examSubjectService) {
        this.examSubjectService = examSubjectService;
    }

    // ================= ASSIGN SUBJECTS TO EXAM & CLASS =================

    /**
     * Bulk assign subjects with max marks to an exam & class
     */
    @PostMapping
    public ResponseEntity<List<ExamSubjectResponse>> assignSubjects(
            @Valid @RequestBody ExamSubjectRequest request) {

        List<ExamSubjectResponse> response =
                examSubjectService.assignSubjectsToExam(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ================= GET SUBJECTS BY EXAM & CLASS =================

    /**
     * Get all ACTIVE subjects for an exam & class
     */
    @GetMapping
    public ResponseEntity<List<ExamSubjectResponse>> getSubjects(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("examId") String examId,
            @RequestParam("classId") String classId) {

        List<ExamSubjectResponse> response =
                examSubjectService.getSubjectsByExamAndClass(
                        schoolId, examId, classId);

        return ResponseEntity.ok(response);
    }

    // ================= UPDATE MAX MARKS =================

    /**
     * Update max marks for a subject in an exam & class
     */
    @PutMapping("/max-marks")
    public ResponseEntity<ExamSubjectResponse> updateMaxMarks(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("examId") String examId,
            @RequestParam("classId") String classId,
            @RequestParam("subjectId") String subjectId,
            @RequestParam("maxMarks") Integer maxMarks) {

        ExamSubjectResponse response =
                examSubjectService.updateMaxMarks(
                        schoolId, examId, classId, subjectId, maxMarks);

        return ResponseEntity.ok(response);
    }

    // ================= CHANGE STATUS =================

    /**
     * Toggle Exam-Subject mapping status
     * ACTIVE ↔ INACTIVE
     */
    @PatchMapping("/status")
    public ResponseEntity<String> changeStatus(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("examId") String examId,
            @RequestParam("classId") String classId,
            @RequestParam("subjectId") String subjectId) {

        String result =
                examSubjectService.changeStatus(
                        schoolId, examId, classId, subjectId);

        return ResponseEntity.ok(result);
    }
}
