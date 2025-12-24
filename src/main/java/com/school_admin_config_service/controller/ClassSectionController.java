package com.school_admin_config_service.controller;


import java.util.List;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.school_admin_config_service.dto.ClassSectionRequest;
import com.school_admin_config_service.dto.ClassSectionResponse;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.service.ClassSectionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/class-sections")
public class ClassSectionController {

    private static final Logger log =
            LoggerFactory.getLogger(ClassSectionController.class);

    private final ClassSectionService classSectionService;

    public ClassSectionController(ClassSectionService classSectionService) {
        this.classSectionService = classSectionService;
    }

    /**
     * Create Class & Section
     * Role: PRINCIPAL
     */
    @PostMapping
    public ResponseEntity<ClassSectionResponse> create(
            @Valid @RequestBody ClassSectionRequest request) {

        log.info("Create ClassSection request: schoolId={}, className={}, section={}",
                request.getSchoolId(), request.getClassName(), request.getSection());

        ClassSectionResponse response =
                classSectionService.create(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get specific ClassSection (school + class + section)
     */
    @GetMapping("/{schoolId}/{className}/{section}")
    public ResponseEntity<ClassSectionResponse> getByClassAndSection(
            @PathVariable("schoolId") String schoolId,
            @PathVariable("className") String className,
            @PathVariable("section") String section) {

        log.info("Fetch ClassSection: schoolId={}, className={}, section={}",
                schoolId, className, section);

        return ResponseEntity.ok(
                classSectionService.getBySchoolAndClassAndSection(
                        schoolId, className, section)
        );
    }

    /**
     * Get all ClassSections for a school
     */
    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<ClassSectionResponse>> getAllBySchool(
            @PathVariable("schoolId") String schoolId) {

        log.info("Fetch all ClassSections for schoolId={}", schoolId);

        return ResponseEntity.ok(
                classSectionService.getAllBySchool(schoolId)
        );
    }

    /**
     * Update ClassSection
     */
    @PutMapping
    public ResponseEntity<ClassSectionResponse> update(
            @Valid @RequestBody ClassSectionRequest request) {

        log.info("Update ClassSection: ");

        return ResponseEntity.ok(
                classSectionService.update(request)
        );
    }

    /**
     * Soft delete ClassSection
     */
    @DeleteMapping("/{schoolId}/{classId}/{section}")
    public ResponseEntity<Void> delete(
            @PathVariable("schoolId") String schoolId,
            @PathVariable("classId") String classId) {

        log.info("Delete ClassSection: schoolId={}, classId={}",
                schoolId, classId);

        classSectionService.delete(schoolId, classId);

        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/status/{schoolId}/{classId}/{status}")
    public ResponseEntity<String> changeStatus(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("classId") String classId,
            @RequestParam("status") RecordStatus status) {

        String result = classSectionService.changeStatus(schoolId, classId, status);
        return ResponseEntity.ok(result);
    }

}
