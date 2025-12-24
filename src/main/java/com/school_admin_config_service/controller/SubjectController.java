package com.school_admin_config_service.controller;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.school_admin_config_service.dto.SubjectRequest;
import com.school_admin_config_service.dto.SubjectResponse;
import com.school_admin_config_service.service.SubjectService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/subjects")
public class SubjectController {

    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    // ================= CREATE =================

    @PostMapping
    public ResponseEntity<SubjectResponse> create(
            @Valid @RequestBody SubjectRequest request) {

        SubjectResponse response = subjectService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ================= GET SPECIFIC =================

    @GetMapping
    public ResponseEntity<SubjectResponse> getById(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("classId") String classId,
            @RequestParam("subjectId") String subjectId) {

        SubjectResponse response =
                subjectService.getBySchoolClassAndSubjectId(
                        schoolId, classId, subjectId);

        return ResponseEntity.ok(response);
    }

    // ================= GET ALL BY CLASS =================

    @GetMapping("/class")
    public ResponseEntity<List<SubjectResponse>> getAllByClass(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("classId") String classId) {

        List<SubjectResponse> responses =
                subjectService.getAllByClass(schoolId, classId);

        return ResponseEntity.ok(responses);
    }

    // ================= GET ALL BY SCHOOL =================

    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<SubjectResponse>> getAllBySchool(
            @PathVariable("schoolId") String schoolId) {

        List<SubjectResponse> responses =
                subjectService.getAllBySchool(schoolId);

        return ResponseEntity.ok(responses);
    }

    // ================= UPDATE =================

    @PutMapping
    public ResponseEntity<SubjectResponse> update(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("classId") String classId,
            @RequestParam("subjectId") String subjectId,
            @Valid @RequestBody SubjectRequest request) {

        SubjectResponse response =
                subjectService.update(
                        schoolId, classId, subjectId, request);

        return ResponseEntity.ok(response);
    }

    // ================= DELETE (SOFT) =================

    @DeleteMapping
    public ResponseEntity<String> delete(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("classId") String classId,
            @RequestParam("subjectId") String subjectId) {

        String result =
                subjectService.delete(schoolId, classId, subjectId);

        return ResponseEntity.ok(result);
    }

}
