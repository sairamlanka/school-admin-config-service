package com.school_admin_config_service.service;

import java.util.List;

import com.school_admin_config_service.dto.DocumentTypeRequest;
import com.school_admin_config_service.dto.DocumentTypeResponse;

public interface DocumentTypeService {

    // CREATE
    DocumentTypeResponse create(DocumentTypeRequest request);

    // GET by business key (PRIMARY)
    DocumentTypeResponse getBySchoolAndDocumentId(
            String schoolId,
            String documentId
    );

    // GET all ACTIVE for school
    List<DocumentTypeResponse> getAllBySchool(String schoolId);

    // GET by role (STUDENT / TEACHER)
    List<DocumentTypeResponse> getBySchoolAndApplicableFor(
            String schoolId,
            String applicableFor
    );

    // UPDATE (documentId IMMUTABLE)
    DocumentTypeResponse update(
            String schoolId,
            String documentId,
            DocumentTypeRequest request
    );

    // SOFT DELETE
    String delete(
            String schoolId,
            String documentId
    );

    // STATUS TOGGLE
    String changeStatus(
            String schoolId,
            String documentId
    );
}
