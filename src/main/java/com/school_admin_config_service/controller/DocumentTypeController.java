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

import com.school_admin_config_service.dto.DocumentTypeRequest;
import com.school_admin_config_service.dto.DocumentTypeResponse;
import com.school_admin_config_service.service.DocumentTypeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/document-types")
public class DocumentTypeController {

    private final DocumentTypeService documentTypeService;

    public DocumentTypeController(DocumentTypeService documentTypeService) {
        this.documentTypeService = documentTypeService;
    }

    // ================= CREATE =================

    @PostMapping
    public ResponseEntity<DocumentTypeResponse> create(
            @Valid @RequestBody DocumentTypeRequest request) {

        DocumentTypeResponse response =
                documentTypeService.create(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // ================= GET BY DOCUMENT ID =================

    @GetMapping
    public ResponseEntity<DocumentTypeResponse> getByDocumentId(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("documentId") String documentId) {

        DocumentTypeResponse response =
                documentTypeService.getBySchoolAndDocumentId(
                        schoolId, documentId);

        return ResponseEntity.ok(response);
    }

    // ================= GET ALL ACTIVE =================

    @GetMapping("/school/{schoolId}")
    public ResponseEntity<List<DocumentTypeResponse>> getAllBySchool(
            @PathVariable("schoolId") String schoolId) {

        List<DocumentTypeResponse> response =
                documentTypeService.getAllBySchool(schoolId);

        return ResponseEntity.ok(response);
    }

    // ================= GET BY ROLE =================

    /**
     * applicableFor:
     * STUDENT / TEACHER
     */
    @GetMapping("/role")
    public ResponseEntity<List<DocumentTypeResponse>> getByRole(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("applicableFor") String applicableFor) {

        List<DocumentTypeResponse> response =
                documentTypeService.getBySchoolAndApplicableFor(
                        schoolId, applicableFor);

        return ResponseEntity.ok(response);
    }

    // ================= UPDATE =================

    @PutMapping
    public ResponseEntity<DocumentTypeResponse> update(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("documentId") String documentId,
            @Valid @RequestBody DocumentTypeRequest request) {

        DocumentTypeResponse response =
                documentTypeService.update(
                        schoolId, documentId, request);

        return ResponseEntity.ok(response);
    }

    // ================= DELETE (SOFT) =================

    @DeleteMapping
    public ResponseEntity<String> delete(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("documentId") String documentId) {

        String result =
                documentTypeService.delete(
                        schoolId, documentId);

        return ResponseEntity.ok(result);
    }

    // ================= CHANGE STATUS =================

    @PatchMapping("/status")
    public ResponseEntity<String> changeStatus(
            @RequestParam("schoolId") String schoolId,
            @RequestParam("documentId") String documentId) {

        String result =
                documentTypeService.changeStatus(
                        schoolId, documentId);

        return ResponseEntity.ok(result);
    }
}
