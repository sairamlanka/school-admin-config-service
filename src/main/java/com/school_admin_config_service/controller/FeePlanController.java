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

import com.school_admin_config_service.dto.FeePlanRequest;
import com.school_admin_config_service.dto.FeePlanResponse;
import com.school_admin_config_service.service.FeePlanService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/fee-plans")
public class FeePlanController {

    private final FeePlanService feePlanService;

    public FeePlanController(FeePlanService feePlanService) {
        this.feePlanService = feePlanService;
    }

    // ================= CREATE =================

    /**
     * Create a new fee plan
     */
    @PostMapping
    public ResponseEntity<FeePlanResponse> create(
            @Valid @RequestBody FeePlanRequest request) {

        FeePlanResponse response = feePlanService.create(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ================= GET BY PLAN CODE =================

    /**
     * Get fee plan by school & plan code
     */
    @GetMapping
    public ResponseEntity<FeePlanResponse> getByCode(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("planCode") String planCode) {

        FeePlanResponse response =
                feePlanService.getBySchoolAndPlanCode(
                        schoolId, planCode);

        return ResponseEntity.ok(response);
    }

    // ================= GET ALL ACTIVE =================

    /**
     * Get all ACTIVE fee plans for a school
     */
    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<FeePlanResponse>> getAllBySchool(
            @PathVariable("schoolId") String schoolId) {

        List<FeePlanResponse> response =
                feePlanService.getAllBySchool(schoolId);

        return ResponseEntity.ok(response);
    }

    // ================= UPDATE =================

    /**
     * Update fee plan details
     */
    @PutMapping
    public ResponseEntity<FeePlanResponse> update(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("planCode") String planCode,
            @Valid @RequestBody FeePlanRequest request) {

        FeePlanResponse response =
                feePlanService.update(
                        schoolId, planCode, request);

        return ResponseEntity.ok(response);
    }

    // ================= DELETE (SOFT) =================

    /**
     * Soft delete fee plan
     */
    @DeleteMapping
    public ResponseEntity<String> delete(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("planCode") String planCode) {

        String result =
                feePlanService.delete(schoolId, planCode);

        return ResponseEntity.ok(result);
    }

    // ================= CHANGE STATUS =================

    /**
     * Toggle fee plan status
     * ACTIVE ↔ INACTIVE
     */
    @PatchMapping("/status")
    public ResponseEntity<String> changeStatus(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("planCode") String planCode) {

        String result =
                feePlanService.changeStatus(schoolId, planCode);

        return ResponseEntity.ok(result);
    }
}
