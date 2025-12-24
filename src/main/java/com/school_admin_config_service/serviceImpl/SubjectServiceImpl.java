package com.school_admin_config_service.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.school_admin_config_service.dto.SubjectRequest;
import com.school_admin_config_service.dto.SubjectResponse;
import com.school_admin_config_service.entity.ClassSectionEntity;
import com.school_admin_config_service.entity.SubjectEntity;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.exception.DuplicateResourceException;
import com.school_admin_config_service.exception.InvalidRequestException;
import com.school_admin_config_service.exception.ResourceNotFoundException;
import com.school_admin_config_service.repository.ClassSectionRepository;
import com.school_admin_config_service.repository.SubjectRepository;
import com.school_admin_config_service.service.SubjectService;

@Service
@Transactional
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private final ClassSectionRepository classSectionRepository;
    private final ModelMapper modelMapper;

    public SubjectServiceImpl(SubjectRepository subjectRepository,
                              ClassSectionRepository classSectionRepository,
                              ModelMapper modelMapper) {
        this.subjectRepository = subjectRepository;
        this.classSectionRepository = classSectionRepository;
        this.modelMapper = modelMapper;
    }

    // ================= CREATE =================

    @Override
    public SubjectResponse create(SubjectRequest request) {

        normalize(request);

        // 1️⃣ Validate Class (must exist & ACTIVE)
        validateClassIsActive(request.getSchoolId(), request.getClassId());

        // 2️⃣ Generate subjectId
        String subjectId = generateSubjectId(
                request.getClassId(),
                request.getSubjectName()
        );

        // 3️⃣ Duplicate check by subjectId (status-aware)
        SubjectEntity existingById =
                subjectRepository.findBySchoolIdAndClassIdAndSubjectId(
                        request.getSchoolId(),
                        request.getClassId(),
                        subjectId
                ).orElse(null);

        if (existingById != null) {
            if (existingById.getStatus() == RecordStatus.ACTIVE) {
                throw new DuplicateResourceException(
                        "Subject already exists with subjectId: " + subjectId);
            } else {
                throw new InvalidRequestException(
                        "Subject exists but is INACTIVE. Please reactivate it.");
            }
        }

        // 4️⃣ Duplicate check by subject name (status-aware)
        SubjectEntity existingByName =
                subjectRepository.findBySchoolIdAndClassIdAndSubjectName(
                        request.getSchoolId(),
                        request.getClassId(),
                        request.getSubjectName()
                ).orElse(null);

        if (existingByName != null) {
            if (existingByName.getStatus() == RecordStatus.ACTIVE) {
                throw new DuplicateResourceException(
                        "Subject already exists with name: "
                                + request.getSubjectName());
            } else {
                throw new InvalidRequestException(
                        "Subject exists but is INACTIVE. Please reactivate it.");
            }
        }

        // 5️⃣ Persist
        SubjectEntity entity = modelMapper.map(request, SubjectEntity.class);
        entity.setSubjectId(subjectId);
        entity.setStatus(RecordStatus.ACTIVE);
        entity.setCreatedBy("SYSTEM"); // later from JWT

        return modelMapper.map(
                subjectRepository.save(entity),
                SubjectResponse.class
        );
    }

    // ================= GET SPECIFIC =================

    @Override
    @Transactional(readOnly = true)
    public SubjectResponse getBySchoolClassAndSubjectId(
            String schoolId, String classId, String subjectId) {

        SubjectEntity entity =
                subjectRepository.findBySchoolIdAndClassIdAndSubjectId(
                        schoolId.trim().toUpperCase(),
                        classId.trim().toUpperCase(),
                        subjectId.trim().toUpperCase()
                ).orElseThrow(() ->
                        new ResourceNotFoundException("Subject not found"));

        return modelMapper.map(entity, SubjectResponse.class);
    }

    // ================= GET ALL BY CLASS =================

    @Override
    @Transactional(readOnly = true)
    public List<SubjectResponse> getAllByClass(
            String schoolId, String classId) {

        return subjectRepository
                .findBySchoolIdAndClassIdAndStatus(
                        schoolId.trim().toUpperCase(),
                        classId.trim().toUpperCase(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(entity ->
                        modelMapper.map(entity, SubjectResponse.class))
                .collect(Collectors.toList());
    }

    // ================= GET ALL BY SCHOOL =================

    @Override
    @Transactional(readOnly = true)
    public List<SubjectResponse> getAllBySchool(String schoolId) {

        return subjectRepository
                .findBySchoolIdAndStatus(
                        schoolId.trim().toUpperCase(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(entity ->
                        modelMapper.map(entity, SubjectResponse.class))
                .collect(Collectors.toList());
    }

    // ================= UPDATE =================

    @Override
    public SubjectResponse update(
            String schoolId,
            String classId,
            String subjectId,
            SubjectRequest request) {

        normalize(request);

        validateClassIsActive(schoolId, classId);

        SubjectEntity existing =
                subjectRepository.findBySchoolIdAndClassIdAndSubjectId(
                        schoolId.trim().toUpperCase(),
                        classId.trim().toUpperCase(),
                        subjectId.trim().toUpperCase()
                ).orElseThrow(() ->
                        new ResourceNotFoundException("Subject not found"));

        if (existing.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Only ACTIVE subject can be updated");
        }

        // Subject name change allowed
        existing.setSubjectName(request.getSubjectName());
        existing.setUpdatedBy("SYSTEM");

        return modelMapper.map(
                subjectRepository.save(existing),
                SubjectResponse.class
        );
    }

    // ================= DELETE (SOFT) =================

    @Override
    public String delete(
            String schoolId,
            String classId,
            String subjectId) {

        try {
            SubjectEntity entity =
                    subjectRepository.findBySchoolIdAndClassIdAndSubjectId(
                            schoolId.trim().toUpperCase(),
                            classId.trim().toUpperCase(),
                            subjectId.trim().toUpperCase()
                    ).orElseThrow(() ->
                            new ResourceNotFoundException("Subject not found"));

            if (entity.getStatus() == RecordStatus.INACTIVE) {
                throw new InvalidRequestException(
                        "Subject already inactive");
            }

            entity.setStatus(RecordStatus.INACTIVE);
            entity.setUpdatedBy("SYSTEM");

            subjectRepository.save(entity);

            return "SUCCESS";

        } catch (Exception ex) {
            // log.error("Subject delete failed", ex);
            return "FAILED";
        }
    }

    // ================= HELPERS =================

    private void normalize(SubjectRequest request) {
        request.setSchoolId(request.getSchoolId().trim().toUpperCase());
        request.setClassId(request.getClassId().trim().toUpperCase());
        request.setSubjectName(request.getSubjectName().trim().toUpperCase());
    }

    /**
     * Validate class exists and is ACTIVE
     */
    private void validateClassIsActive(String schoolId, String classId) {

        List<ClassSectionEntity> sections =
                classSectionRepository.findBySchoolIdAndClassId(
                        schoolId.trim().toUpperCase(),
                        classId.trim().toUpperCase()
                );

        if (sections.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Class not found: " + classId);
        }

        boolean anyActive = sections.stream()
                .anyMatch(s -> s.getStatus() == RecordStatus.ACTIVE);

        if (!anyActive) {
            throw new InvalidRequestException(
                    "Class is INACTIVE: " + classId);
        }
    }

    /**
     * subjectId = last 3 chars of classId + first 3 chars of subjectName
     * Example: VNK0001A + MATHS → 01AMAT
     */
    private String generateSubjectId(String classId, String subjectName) {

        String classPart = classId.substring(classId.length() - 3);

        String subjectPart = subjectName.toUpperCase();
        if (subjectPart.length() > 3) {
            subjectPart = subjectPart.substring(0, 3);
        }

        while (subjectPart.length() < 3) {
            subjectPart = subjectPart + "X";
        }

        return (classPart +"-"+ subjectPart).toUpperCase();
    }
}
