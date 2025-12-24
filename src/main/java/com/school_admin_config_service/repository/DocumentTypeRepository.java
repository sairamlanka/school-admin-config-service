package com.school_admin_config_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.school_admin_config_service.entity.DocumentTypeEntity;
import com.school_admin_config_service.enums.RecordStatus;

@Repository
public interface DocumentTypeRepository
        extends JpaRepository<DocumentTypeEntity, Long> {

    // PRIMARY business key
    Optional<DocumentTypeEntity> findBySchoolIdAndDocumentId(
            String schoolId,
            String documentId
    );

    // Duplicate name protection (same school)
    Optional<DocumentTypeEntity> findBySchoolIdAndDocumentName(
            String schoolId,
            String documentName
    );

    // Admin usage
    List<DocumentTypeEntity> findBySchoolIdAndStatus(
            String schoolId,
            RecordStatus status
    );

    // Student / Teacher usage
    List<DocumentTypeEntity> findBySchoolIdAndStatusAndApplicableForIn(
            String schoolId,
            RecordStatus status,
            List<String> applicableFor
    );
}
