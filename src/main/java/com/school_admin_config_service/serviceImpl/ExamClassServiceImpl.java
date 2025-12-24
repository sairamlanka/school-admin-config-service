package com.school_admin_config_service.serviceImpl;


import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.school_admin_config_service.dto.ExamClassRequest;
import com.school_admin_config_service.dto.ExamClassResponse;
import com.school_admin_config_service.dto.SchoolResponse;
import com.school_admin_config_service.entity.ClassSectionEntity;
import com.school_admin_config_service.entity.ExamClassEntity;
import com.school_admin_config_service.entity.ExamEntity;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.exception.DuplicateResourceException;
import com.school_admin_config_service.exception.InvalidRequestException;
import com.school_admin_config_service.exception.ResourceNotFoundException;
import com.school_admin_config_service.repository.ClassSectionRepository;
import com.school_admin_config_service.repository.ExamClassRepository;
import com.school_admin_config_service.repository.ExamRepository;
import com.school_admin_config_service.service.ExamClassService;

@Service
@Transactional
public class ExamClassServiceImpl implements ExamClassService {

    private final ExamClassRepository examClassRepository;
    private final ExamRepository examRepository;
    private final ClassSectionRepository classSectionRepository;
    private final SchoolWebClient schoolWebClient;
    private final ModelMapper modelMapper;

    public ExamClassServiceImpl(
            ExamClassRepository examClassRepository,
            ExamRepository examRepository,
            ClassSectionRepository classSectionRepository,
            SchoolWebClient schoolWebClient,
            ModelMapper modelMapper) {

        this.examClassRepository = examClassRepository;
        this.examRepository = examRepository;
        this.classSectionRepository = classSectionRepository;
        this.schoolWebClient = schoolWebClient;
        this.modelMapper = modelMapper;
    }

    // ================= ASSIGN CLASSES =================

    @Override
    public List<ExamClassResponse> assignClassesToExam(
            ExamClassRequest request) {

        normalize(request);

        // 1️⃣ Validate school (safe side)
        validateSchoolIsActive(request.getSchoolId());

        // 2️⃣ Validate exam
        ExamEntity exam = examRepository
                .findBySchoolIdAndExamId(
                        request.getSchoolId(),
                        request.getExamId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Exam not found"));

        if (exam.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Exam is not ACTIVE");
        }

        List<ExamClassResponse> responses = new ArrayList<>();

        // 3️⃣ Process each class
        for (String classId : request.getClassIds()) {

            classId = classId.trim().toUpperCase();

            // 3.1 Validate class exists & ACTIVE
            validateClassIsActive(
                    request.getSchoolId(), classId);

            // 3.2 Check existing mapping
            ExamClassEntity existing =
                    examClassRepository
                            .findBySchoolIdAndExamIdAndClassId(
                                    request.getSchoolId(),
                                    request.getExamId(),
                                    classId)
                            .orElse(null);

            if (existing != null) {

                if (existing.getStatus() == RecordStatus.ACTIVE) {
                    throw new DuplicateResourceException(
                            "Class already assigned to exam: "
                                    + classId);
                } else {
                    // Reactivate
                    existing.setStatus(RecordStatus.ACTIVE);
                    existing.setUpdatedBy("SYSTEM");

                    responses.add(
                            modelMapper.map(
                                    examClassRepository.save(existing),
                                    ExamClassResponse.class));
                    continue;
                }
            }

            // 3.3 Create new mapping
            ExamClassEntity entity =
                    ExamClassEntity.builder()
                            .schoolId(request.getSchoolId())
                            .examId(request.getExamId())
                            .classId(classId)
                            .status(RecordStatus.ACTIVE)
                            .build();

            entity.setCreatedBy("SYSTEM");

            responses.add(
                    modelMapper.map(
                            examClassRepository.save(entity),
                            ExamClassResponse.class));
        }

        return responses;
    }

    // ================= GET CLASSES BY EXAM =================

    @Override
    @Transactional(readOnly = true)
    public List<ExamClassResponse> getClassesByExam(
            String schoolId, String examId) {

        return examClassRepository
                .findBySchoolIdAndExamIdAndStatus(
                        schoolId.trim().toUpperCase(),
                        examId.trim().toUpperCase(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(entity ->
                        modelMapper.map(entity, ExamClassResponse.class))
                .collect(Collectors.toList());
    }

    // ================= GET EXAMS BY CLASS =================

    @Override
    @Transactional(readOnly = true)
    public List<ExamClassResponse> getExamsByClass(
            String schoolId, String classId) {

        return examClassRepository
                .findBySchoolIdAndClassIdAndStatus(
                        schoolId.trim().toUpperCase(),
                        classId.trim().toUpperCase(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(entity ->
                        modelMapper.map(entity, ExamClassResponse.class))
                .collect(Collectors.toList());
    }

    // ================= CHANGE STATUS =================

    @Override
    public String changeStatus(
            String schoolId,
            String examId,
            String classId) {

        try {
            schoolId = schoolId.trim().toUpperCase();
            examId = examId.trim().toUpperCase();
            classId = classId.trim().toUpperCase();

            validateSchoolIsActive(schoolId);

            ExamClassEntity entity =
                    examClassRepository
                            .findBySchoolIdAndExamIdAndClassId(
                                    schoolId, examId, classId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Exam-Class mapping not found"));

            // Toggle status
            if (entity.getStatus() == RecordStatus.ACTIVE) {
                entity.setStatus(RecordStatus.INACTIVE);
            } else {
                entity.setStatus(RecordStatus.ACTIVE);
            }

            entity.setUpdatedBy("SYSTEM");
            examClassRepository.save(entity);

            return "SUCCESS";

        } catch (Exception ex) {
            // log.error("Exam-Class status change failed", ex);
            return "FAILED";
        }
    }

    // ================= HELPERS =================

    private void normalize(ExamClassRequest request) {
        request.setSchoolId(request.getSchoolId().trim().toUpperCase());
        request.setExamId(request.getExamId().trim().toUpperCase());

        request.setClassIds(
                request.getClassIds()
                        .stream()
                        .map(c -> c.trim().toUpperCase())
                        .collect(Collectors.toList()));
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

    private void validateClassIsActive(
            String schoolId, String classId) {

        List<ClassSectionEntity> sections =
                classSectionRepository
                        .findBySchoolIdAndClassId(schoolId, classId);

        if (sections.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Class not found: " + classId);
        }

        boolean active =
                sections.stream()
                        .anyMatch(s ->
                                s.getStatus() == RecordStatus.ACTIVE);

        if (!active) {
            throw new InvalidRequestException(
                    "Class is not ACTIVE: " + classId);
        }
    }
}
