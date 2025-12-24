package com.school_admin_config_service.controller;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.school_admin_config_service.dto.ExamClassRequest;
import com.school_admin_config_service.dto.ExamClassResponse;
import com.school_admin_config_service.service.ExamClassService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/exam-classes")
public class ExamClassController {

    private final ExamClassService examClassService;

    public ExamClassController(ExamClassService examClassService) {
        this.examClassService = examClassService;
    }

    // ================= ASSIGN CLASSES TO EXAM =================

    /**
     * Bulk assign classes to an exam
     */
    @PostMapping
    public ResponseEntity<List<ExamClassResponse>> assignClasses(
            @Valid @RequestBody ExamClassRequest request) {

        List<ExamClassResponse> response =
                examClassService.assignClassesToExam(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ================= GET CLASSES BY EXAM =================

    /**
     * Get all ACTIVE classes assigned to an exam
     */
    @GetMapping("/by-exam")
    public ResponseEntity<List<ExamClassResponse>> getClassesByExam(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("examId") String examId) {

        List<ExamClassResponse> response =
                examClassService.getClassesByExam(schoolId, examId);

        return ResponseEntity.ok(response);
    }

    // ================= GET EXAMS BY CLASS =================

    /**
     * Get all ACTIVE exams assigned to a class
     */
    @GetMapping("/by-class")
    public ResponseEntity<List<ExamClassResponse>> getExamsByClass(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("classId") String classId) {

        List<ExamClassResponse> response =
                examClassService.getExamsByClass(schoolId, classId);

        return ResponseEntity.ok(response);
    }

    // ================= CHANGE STATUS =================

    /**
     * Toggle Exam-Class mapping status
     * ACTIVE ↔ INACTIVE
     */
    @PatchMapping("/status")
    public ResponseEntity<String> changeStatus(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("examId") String examId,
            @RequestParam("classId") String classId) {

        String result =
                examClassService.changeStatus(schoolId, examId, classId);

        return ResponseEntity.ok(result);
    }
}
