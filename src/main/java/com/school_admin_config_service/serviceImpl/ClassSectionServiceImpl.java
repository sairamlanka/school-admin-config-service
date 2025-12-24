package com.school_admin_config_service.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.school_admin_config_service.dto.ClassSectionRequest;
import com.school_admin_config_service.dto.ClassSectionResponse;
import com.school_admin_config_service.dto.SchoolResponse;
import com.school_admin_config_service.entity.ClassSectionEntity;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.exception.DuplicateResourceException;
import com.school_admin_config_service.exception.InvalidRequestException;
import com.school_admin_config_service.exception.ResourceNotFoundException;
import com.school_admin_config_service.repository.ClassSectionRepository;
import com.school_admin_config_service.service.ClassSectionService;


@Service
@Transactional
public class ClassSectionServiceImpl implements ClassSectionService {

    private final ClassSectionRepository repository;
    private final ModelMapper modelMapper;
    private final SchoolWebClient schoolWebClient;

    public ClassSectionServiceImpl(ClassSectionRepository repository,
                                   ModelMapper modelMapper,
                                   SchoolWebClient schoolWebClient) {
        this.repository = repository;
        this.modelMapper = modelMapper;
        this.schoolWebClient = schoolWebClient;
    }

    // ================= CREATE =================

    @Override
    public ClassSectionResponse create(ClassSectionRequest request) {

        normalize(request);

        // 1️⃣ Validate school
        validateSchoolIsActive(request.getSchoolId());

        // 2️⃣ Check duplicate by business key (status-aware)
        ClassSectionEntity existingByBusinessKey =
                repository.findBySchoolIdAndClassNameAndSection(
                        request.getSchoolId(),
                        request.getClassName(),
                        request.getSection()
                ).orElse(null);

        if (existingByBusinessKey != null) {
            if (existingByBusinessKey.getStatus() == RecordStatus.ACTIVE) {
                throw new DuplicateResourceException(
                        "ClassSection already exists for classId "
                                + request.getClassName()
                                + " and section "
                                + request.getSection());
            } else {
                throw new InvalidRequestException(
                        "ClassSection exists but is INACTIVE. Please reactivate it.");
            }
        }

        // 3️⃣ Check duplicate by human-readable key (status-aware)
        ClassSectionEntity existingByName =
                repository.findBySchoolIdAndClassNameAndSection(
                        request.getSchoolId(),
                        request.getClassName(),
                        request.getSection()
                ).orElse(null);

        if (existingByName != null) {
            if (existingByName.getStatus() == RecordStatus.ACTIVE) {
                throw new DuplicateResourceException(
                        "ClassSection already exists for className "
                                + request.getClassName()
                                + " and section "
                                + request.getSection());
            } else {
                throw new InvalidRequestException(
                        "ClassSection exists but is INACTIVE. Please reactivate it.");
            }
        }

        // 4️⃣ Persist
        ClassSectionEntity entity =
                modelMapper.map(request, ClassSectionEntity.class);

        entity.setStatus(RecordStatus.ACTIVE);
        entity.setCreatedBy("SYSTEM"); // later from JWT

        return modelMapper.map(
                repository.save(entity),
                ClassSectionResponse.class
        );
    }

    // ================= GET SPECIFIC =================

    @Override
    @Transactional(readOnly = true)
    public ClassSectionResponse getBySchoolAndClassAndSection(
            String schoolId, String className, String section) {

        ClassSectionEntity entity = repository
                .findBySchoolIdAndClassNameAndSection(
                        schoolId.trim(),
                        className.trim(),
                        section.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException("ClassSection not found"));

        return modelMapper.map(entity, ClassSectionResponse.class);
    }

    // ================= GET ALL BY SCHOOL =================

    @Override
    @Transactional(readOnly = true)
    public List<ClassSectionResponse> getAllBySchool(String schoolId) {

        return repository
                .findBySchoolIdAndStatus(
                        schoolId.trim(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(entity ->
                        modelMapper.map(entity, ClassSectionResponse.class))
                .collect(Collectors.toList());
    }

    // ================= GET SECTIONS BY CLASS =================

    @Override
    @Transactional(readOnly = true)
    public List<ClassSectionResponse> getAllSectionsByClass(
            String schoolId, String classId) {

        return repository
                .findBySchoolIdAndClassIdAndStatus(
                        schoolId.trim(),
                        classId.trim(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(entity ->
                        modelMapper.map(entity, ClassSectionResponse.class))
                .collect(Collectors.toList());
    }

    // ================= UPDATE =================

    @Override
    public ClassSectionResponse update(ClassSectionRequest request) {

        normalize(request);

        validateSchoolIsActive(request.getSchoolId());

        ClassSectionEntity existing = repository
                .findBySchoolIdAndClassNameAndSection(
                        request.getSchoolId(),
                        request.getClassName(),
                        request.getSection())
                .orElseThrow(() ->
                        new ResourceNotFoundException("ClassSection not found"));

        if (existing.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Only ACTIVE ClassSection can be updated");
        }

        // Only className allowed to change
        existing.setClassName(request.getClassName());
        existing.setUpdatedBy("SYSTEM");

        return modelMapper.map(
                repository.save(existing),
                ClassSectionResponse.class
        );
    }

    // ================= DELETE (SOFT) =================

    @Override
    public void delete(String schoolId, String classId) {

        List<ClassSectionEntity> entities = repository
                .findBySchoolIdAndClassId(
                        schoolId.trim(),
                        classId.trim());

        if (entities.isEmpty()) {
            throw new ResourceNotFoundException("ClassSection not found");
        }

        for (ClassSectionEntity entity : entities) {
            if (entity.getStatus() == RecordStatus.INACTIVE) {
                throw new InvalidRequestException(
                        "ClassSection already inactive for section: " + entity.getSection());
            }

            entity.setStatus(RecordStatus.INACTIVE);
            entity.setUpdatedBy("SYSTEM");
        }

        repository.saveAll(entities);
    }


    // ================= HELPERS =================

    private void normalize(ClassSectionRequest request) {

        request.setSchoolId(request.getSchoolId().trim().toUpperCase());
        request.setClassName(request.getClassName().trim().toUpperCase());
        request.setSection(request.getSection().trim().toUpperCase());

        // Generate deterministic classId
        request.setClassId(
                generateClassId(
                        request.getSchoolId(),
                        request.getClassName(),
                        request.getSection()
                )
        );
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

    /**
     * classId format:
     * schoolPrefix(3) + classPart(5)
     * Example: VNK0001A
     */
    private String generateClassId(String schoolId,
                                   String className,
                                   String section) {

        String schoolPrefix = schoolId.substring(0, 3).toUpperCase();
        String classPart = (className +"-"+ section).toUpperCase();

        // Trim from END if more than 5
        if (classPart.length() > 5) {
            classPart = classPart.substring(0, 5);
        }

        // Left pad with 0 if less than 5
        while (classPart.length() < 5) {
            classPart = "0" + classPart;
        }

        return schoolPrefix + classPart; // total length = 8
    }
    
    @Override
    public String changeStatus(String schoolId,
                               String classId,
                               RecordStatus targetStatus) {

        try {
            schoolId = schoolId.trim().toUpperCase();
            classId = classId.trim().toUpperCase();

            // 1️⃣ Validate school
            validateSchoolIsActive(schoolId);

            // 2️⃣ Fetch all sections for the class
            List<ClassSectionEntity> sections =
                    repository.findBySchoolIdAndClassId(schoolId, classId);

            if (sections.isEmpty()) {
                throw new ResourceNotFoundException(
                        "No ClassSection found for classId: " + classId);
            }

            // 3️⃣ Check current status
            RecordStatus currentStatus = sections.get(0).getStatus();

            if (currentStatus == targetStatus) {
                throw new InvalidRequestException(
                        "ClassSection already in status: " + targetStatus);
            }

            // 4️⃣ Update status for all sections
            sections.forEach(section -> {
                section.setStatus(targetStatus);
                section.setUpdatedBy("SYSTEM"); // later from JWT
            });

            repository.saveAll(sections);

            return "SUCCESS";

        } catch (Exception ex) {
            // Optional: log exception here
            return "FAILED";
        }
    }

}
