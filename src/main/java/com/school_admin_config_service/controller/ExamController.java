package com.school_admin_config_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.school_admin_config_service.dto.ExamRequest;
import com.school_admin_config_service.dto.ExamResponse;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.service.ExamService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    // ================= CREATE =================

    @PostMapping
    public ResponseEntity<ExamResponse> create(
            @Valid @RequestBody ExamRequest request) {

        ExamResponse response = examService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ================= GET SPECIFIC =================

    @GetMapping
    public ResponseEntity<ExamResponse> getById(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("examId") String examId) {

        ExamResponse response =
                examService.getBySchoolAndExamId(schoolId, examId);

        return ResponseEntity.ok(response);
    }

    // ================= GET ALL BY SCHOOL =================

    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<ExamResponse>> getAllBySchool(
            @PathVariable("schoolId") String schoolId) {

        List<ExamResponse> responses =
                examService.getAllBySchool(schoolId);

        return ResponseEntity.ok(responses);
    }

    // ================= GET ALL BY SCHOOL & ACADEMIC YEAR =================

    @GetMapping("/school/{schoolId}/year/{academicYear}")
    public ResponseEntity<List<ExamResponse>> getAllBySchoolAndAcademicYear(
            @PathVariable("schoolId") String schoolId,
            @PathVariable("academicYear") String academicYear) {

        List<ExamResponse> responses =
                examService.getAllBySchoolAndAcademicYear(
                        schoolId, academicYear);

        return ResponseEntity.ok(responses);
    }

    // ================= UPDATE =================

    @PutMapping
    public ResponseEntity<ExamResponse> update(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("examId") String examId,
            @Valid @RequestBody ExamRequest request) {

        ExamResponse response =
                examService.update(schoolId, examId, request);

        return ResponseEntity.ok(response);
    }

    // ================= DELETE (SOFT) =================

    @DeleteMapping
    public ResponseEntity<String> delete(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("examId") String examId) {

        String result = examService.delete(schoolId, examId);
        return ResponseEntity.ok(result);
    }
    
    @PatchMapping("/status")
    public ResponseEntity<String> changeStatus(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("examId") String examId,
            @RequestParam("status") RecordStatus status) {

        String result =
                examService.changeStatus(schoolId, examId, status);

        return ResponseEntity.ok(result);
    }

}
