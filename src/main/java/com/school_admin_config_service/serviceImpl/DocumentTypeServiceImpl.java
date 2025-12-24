package com.school_admin_config_service.serviceImpl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.school_admin_config_service.dto.DocumentTypeRequest;
import com.school_admin_config_service.dto.DocumentTypeResponse;
import com.school_admin_config_service.dto.SchoolResponse;
import com.school_admin_config_service.entity.DocumentTypeEntity;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.exception.DuplicateResourceException;
import com.school_admin_config_service.exception.InvalidRequestException;
import com.school_admin_config_service.exception.ResourceNotFoundException;
import com.school_admin_config_service.repository.DocumentTypeRepository;
import com.school_admin_config_service.service.DocumentTypeService;

@Service
@Transactional
public class DocumentTypeServiceImpl implements DocumentTypeService {

    private static final List<String> ALLOWED_APPLICABLE_FOR =
            Arrays.asList("STUDENT", "TEACHER", "BOTH");

    private final DocumentTypeRepository repository;
    private final SchoolWebClient schoolWebClient;
    private final ModelMapper modelMapper;

    public DocumentTypeServiceImpl(
            DocumentTypeRepository repository,
            SchoolWebClient schoolWebClient,
            ModelMapper modelMapper) {

        this.repository = repository;
        this.schoolWebClient = schoolWebClient;
        this.modelMapper = modelMapper;
    }

    // ================= CREATE =================

    @Override
    public DocumentTypeResponse create(DocumentTypeRequest request) {

        normalize(request);
        validateSchoolIsActive(request.getSchoolId());
        validateApplicableFor(request.getApplicableFor());

        String documentId =
                generateDocumentId(
                        request.getSchoolId(),
                        request.getDocumentName());

        repository
                .findBySchoolIdAndDocumentId(
                        request.getSchoolId(), documentId)
                .ifPresent(existing -> {
                    if (existing.getStatus() == RecordStatus.ACTIVE) {
                        throw new DuplicateResourceException(
                                "Document type already exists: " + documentId);
                    }

                    // Reactivate
                    existing.setDocumentName(request.getDocumentName());
                    existing.setApplicableFor(request.getApplicableFor());
                    existing.setMandatory(request.getMandatory());
                    existing.setStatus(RecordStatus.ACTIVE);
                    existing.setUpdatedBy("SYSTEM");
                    repository.save(existing);

                    throw new InvalidRequestException(
                            "Document type was inactive and reactivated");
                });

        DocumentTypeEntity entity =
                DocumentTypeEntity.builder()
                        .schoolId(request.getSchoolId())
                        .documentId(documentId)
                        .documentName(request.getDocumentName())
                        .applicableFor(request.getApplicableFor())
                        .mandatory(request.getMandatory())
                        .status(RecordStatus.ACTIVE)
                        .build();

        entity.setCreatedBy("SYSTEM");

        return modelMapper.map(
                repository.save(entity),
                DocumentTypeResponse.class);
    }

    // ================= GET BY DOCUMENT ID =================

    @Override
    @Transactional(readOnly = true)
    public DocumentTypeResponse getBySchoolAndDocumentId(
            String schoolId, String documentId) {

        DocumentTypeEntity entity =
                repository
                        .findBySchoolIdAndDocumentId(
                                schoolId.trim().toUpperCase(),
                                documentId.trim().toUpperCase())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Document type not found"));

        if (entity.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Document type is INACTIVE");
        }

        return modelMapper.map(entity, DocumentTypeResponse.class);
    }

    // ================= GET ALL =================

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTypeResponse> getAllBySchool(String schoolId) {

        return repository
                .findBySchoolIdAndStatus(
                        schoolId.trim().toUpperCase(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(e -> modelMapper.map(e, DocumentTypeResponse.class))
                .collect(Collectors.toList());
    }

    // ================= GET BY ROLE =================

    @Override
    @Transactional(readOnly = true)
    public List<DocumentTypeResponse> getBySchoolAndApplicableFor(
            String schoolId,
            String applicableFor) {

        applicableFor = applicableFor.trim().toUpperCase();
        validateApplicableFor(applicableFor);

        List<String> roles =
                "BOTH".equals(applicableFor)
                        ? List.of("BOTH")
                        : List.of(applicableFor, "BOTH");

        return repository
                .findBySchoolIdAndStatusAndApplicableForIn(
                        schoolId.trim().toUpperCase(),
                        RecordStatus.ACTIVE,
                        roles)
                .stream()
                .map(e -> modelMapper.map(e, DocumentTypeResponse.class))
                .collect(Collectors.toList());
    }

    // ================= UPDATE =================

    @Override
    public DocumentTypeResponse update(
            String schoolId,
            String documentId,
            DocumentTypeRequest request) {

        normalize(request);
        validateApplicableFor(request.getApplicableFor());

        DocumentTypeEntity entity =
                repository
                        .findBySchoolIdAndDocumentId(
                                schoolId.trim().toUpperCase(),
                                documentId.trim().toUpperCase())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Document type not found"));

        if (entity.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Cannot update INACTIVE document type");
        }

        // documentId IMMUTABLE
        entity.setDocumentName(request.getDocumentName());
        entity.setApplicableFor(request.getApplicableFor());
        entity.setMandatory(request.getMandatory());
        entity.setUpdatedBy("SYSTEM");

        return modelMapper.map(
                repository.save(entity),
                DocumentTypeResponse.class);
    }

    // ================= DELETE =================

    @Override
    public String delete(String schoolId, String documentId) {

        DocumentTypeEntity entity =
                repository
                        .findBySchoolIdAndDocumentId(
                                schoolId.trim().toUpperCase(),
                                documentId.trim().toUpperCase())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Document type not found"));

        if (entity.getStatus() == RecordStatus.INACTIVE) {
            throw new InvalidRequestException(
                    "Document type already INACTIVE");
        }

        entity.setStatus(RecordStatus.INACTIVE);
        entity.setUpdatedBy("SYSTEM");
        repository.save(entity);

        return "SUCCESS";
    }

    // ================= CHANGE STATUS =================

    @Override
    public String changeStatus(String schoolId, String documentId) {

        DocumentTypeEntity entity =
                repository
                        .findBySchoolIdAndDocumentId(
                                schoolId.trim().toUpperCase(),
                                documentId.trim().toUpperCase())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Document type not found"));

        entity.setStatus(
                entity.getStatus() == RecordStatus.ACTIVE
                        ? RecordStatus.INACTIVE
                        : RecordStatus.ACTIVE);

        entity.setUpdatedBy("SYSTEM");
        repository.save(entity);

        return "SUCCESS";
    }

    // ================= HELPERS =================

    private void normalize(DocumentTypeRequest request) {
        request.setSchoolId(request.getSchoolId().trim().toUpperCase());
        request.setDocumentName(request.getDocumentName().trim());
        request.setApplicableFor(
                request.getApplicableFor().trim().toUpperCase());
    }

    private void validateApplicableFor(String applicableFor) {
        if (!ALLOWED_APPLICABLE_FOR.contains(applicableFor)) {
            throw new InvalidRequestException(
                    "Invalid applicableFor. Allowed: STUDENT, TEACHER, BOTH");
        }
    }

    private String generateDocumentId(
            String schoolId, String documentName) {

        String schoolPart = schoolId.substring(0, 3).toUpperCase();

        String docPart =
                documentName
                        .replaceAll("\\s+", "")
                        .toUpperCase();

        if (docPart.length() > 3) {
            docPart = docPart.substring(0, 3);
        }

        return schoolPart + "-" + docPart; // 7 chars
    }

    private void validateSchoolIsActive(String schoolId) {

        SchoolResponse school =
                schoolWebClient.isSchoolExists(schoolId);

        if (school == null) {
            throw new ResourceNotFoundException(
                    "School not found: " + schoolId);
        }

        if (!"ACTIVE".equalsIgnoreCase(school.getStatus())) {
            throw new InvalidRequestException(
                    "School is not ACTIVE: " + schoolId);
        }
    }
}
