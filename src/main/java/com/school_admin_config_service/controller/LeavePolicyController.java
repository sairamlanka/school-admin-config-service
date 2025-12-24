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

import com.school_admin_config_service.dto.LeavePolicyRequest;
import com.school_admin_config_service.dto.LeavePolicyResponse;
import com.school_admin_config_service.service.LeavePolicyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/leave-policies")
public class LeavePolicyController {

    private final LeavePolicyService leavePolicyService;

    public LeavePolicyController(LeavePolicyService leavePolicyService) {
        this.leavePolicyService = leavePolicyService;
    }

    // ================= CREATE =================

    /**
     * Create a new leave policy
     */
    @PostMapping
    public ResponseEntity<LeavePolicyResponse> create(
            @Valid @RequestBody LeavePolicyRequest request) {

        LeavePolicyResponse response =
                leavePolicyService.create(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ================= GET BY LEAVE CODE =================

    /**
     * Get leave policy by schoolId & leaveCode
     */
    @GetMapping
    public ResponseEntity<LeavePolicyResponse> getByCode(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("leaveCode") String leaveCode) {

        LeavePolicyResponse response =
                leavePolicyService.getBySchoolAndLeaveCode(
                        schoolId, leaveCode);

        return ResponseEntity.ok(response);
    }

    // ================= GET ALL ACTIVE =================

    /**
     * Get all ACTIVE leave policies for a school
     */
    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<LeavePolicyResponse>> getAllBySchool(
            @PathVariable("schoolId") String schoolId) {

        List<LeavePolicyResponse> response =
                leavePolicyService.getAllBySchool(schoolId);

        return ResponseEntity.ok(response);
    }

    // ================= UPDATE =================

    /**
     * Update leave policy
     */
    @PutMapping
    public ResponseEntity<LeavePolicyResponse> update(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("leaveCode") String leaveCode,
            @Valid @RequestBody LeavePolicyRequest request) {

        LeavePolicyResponse response =
                leavePolicyService.update(
                        schoolId, leaveCode, request);

        return ResponseEntity.ok(response);
    }

    // ================= DELETE (SOFT) =================

    /**
     * Soft delete leave policy
     */
    @DeleteMapping
    public ResponseEntity<String> delete(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("leaveCode") String leaveCode) {

        String result =
                leavePolicyService.delete(schoolId, leaveCode);

        return ResponseEntity.ok(result);
    }

    // ================= CHANGE STATUS =================

    /**
     * Toggle leave policy status
     * ACTIVE ↔ INACTIVE
     */
    @PatchMapping("/status")
    public ResponseEntity<String> changeStatus(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("leaveCode") String leaveCode) {

        String result =
                leavePolicyService.changeStatus(
                        schoolId, leaveCode);

        return ResponseEntity.ok(result);
    }
}
