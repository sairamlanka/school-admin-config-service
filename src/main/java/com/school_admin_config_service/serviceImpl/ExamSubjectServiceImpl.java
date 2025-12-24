package com.school_admin_config_service.serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.school_admin_config_service.dto.ExamSubjectRequest;
import com.school_admin_config_service.dto.ExamSubjectResponse;
import com.school_admin_config_service.dto.SchoolResponse;
import com.school_admin_config_service.entity.ExamClassEntity;
import com.school_admin_config_service.entity.ExamEntity;
import com.school_admin_config_service.entity.ExamSubjectEntity;
import com.school_admin_config_service.entity.SubjectEntity;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.exception.DuplicateResourceException;
import com.school_admin_config_service.exception.InvalidRequestException;
import com.school_admin_config_service.exception.ResourceNotFoundException;
import com.school_admin_config_service.repository.ExamClassRepository;
import com.school_admin_config_service.repository.ExamRepository;
import com.school_admin_config_service.repository.ExamSubjectRepository;
import com.school_admin_config_service.repository.SubjectRepository;
import com.school_admin_config_service.service.ExamSubjectService;

@Service
@Transactional
public class ExamSubjectServiceImpl implements ExamSubjectService {

    private final ExamSubjectRepository examSubjectRepository;
    private final ExamRepository examRepository;
    private final ExamClassRepository examClassRepository;
    private final SubjectRepository subjectRepository;
    private final SchoolWebClient schoolWebClient;
    private final ModelMapper modelMapper;

    public ExamSubjectServiceImpl(
            ExamSubjectRepository examSubjectRepository,
            ExamRepository examRepository,
            ExamClassRepository examClassRepository,
            SubjectRepository subjectRepository,
            SchoolWebClient schoolWebClient,
            ModelMapper modelMapper) {

        this.examSubjectRepository = examSubjectRepository;
        this.examRepository = examRepository;
        this.examClassRepository = examClassRepository;
        this.subjectRepository = subjectRepository;
        this.schoolWebClient = schoolWebClient;
        this.modelMapper = modelMapper;
    }

    // ================= ASSIGN SUBJECTS =================

    @Override
    public List<ExamSubjectResponse> assignSubjectsToExam(
            ExamSubjectRequest request) {

        normalize(request);

        // 1️⃣ Validate school (safe side)
        validateSchoolIsActive(request.getSchoolId());

        // 2️⃣ Validate exam
        ExamEntity exam =
                examRepository.findBySchoolIdAndExamId(
                        request.getSchoolId(),
                        request.getExamId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Exam not found"));

        if (exam.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException("Exam is not ACTIVE");
        }

        // 3️⃣ Validate exam-class mapping
        ExamClassEntity examClass =
                examClassRepository
                        .findBySchoolIdAndExamIdAndClassId(
                                request.getSchoolId(),
                                request.getExamId(),
                                request.getClassId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Class not assigned to exam"));

        if (examClass.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Exam-Class mapping is INACTIVE");
        }

        List<ExamSubjectResponse> responses = new ArrayList<>();

        // 4️⃣ Process each subject
        for (ExamSubjectRequest.SubjectMaxMarks sm :
                request.getSubjects()) {

            String subjectId = sm.getSubjectId().trim().toUpperCase();

            if (sm.getMaxMarks() <= 0) {
                throw new InvalidRequestException(
                        "Max marks must be greater than 0");
            }

            // 4.1 Validate subject
            SubjectEntity subject =
                    subjectRepository
                            .findBySchoolIdAndClassIdAndSubjectId(
                                    request.getSchoolId(),
                                    request.getClassId(),
                                    subjectId)
                            .orElseThrow(() ->
                                    new InvalidRequestException(
                                            "Subject " + subjectId
                                            + " is not associated with class "
                                            + request.getClassId()));


            if (subject.getStatus() != RecordStatus.ACTIVE) {
                throw new InvalidRequestException(
                        "Subject is not ACTIVE: " + subjectId);
            }

            // 4.2 Check existing mapping
            ExamSubjectEntity existing =
                    examSubjectRepository
                            .findBySchoolIdAndExamIdAndClassIdAndSubjectId(
                                    request.getSchoolId(),
                                    request.getExamId(),
                                    request.getClassId(),
                                    subjectId)
                            .orElse(null);

            if (existing != null) {

                if (existing.getStatus() == RecordStatus.ACTIVE) {
                    throw new DuplicateResourceException(
                            "Subject already assigned: " + subjectId);
                }

                // Reactivate
                existing.setMaxMarks(sm.getMaxMarks());
                existing.setStatus(RecordStatus.ACTIVE);
                existing.setUpdatedBy("SYSTEM");

                responses.add(
                        modelMapper.map(
                                examSubjectRepository.save(existing),
                                ExamSubjectResponse.class));
                continue;
            }

            // 4.3 Create new mapping
            ExamSubjectEntity entity =
                    ExamSubjectEntity.builder()
                            .schoolId(request.getSchoolId())
                            .examId(request.getExamId())
                            .classId(request.getClassId())
                            .subjectId(subjectId)
                            .maxMarks(sm.getMaxMarks())
                            .status(RecordStatus.ACTIVE)
                            .build();

            entity.setCreatedBy("SYSTEM");

            responses.add(
                    modelMapper.map(
                            examSubjectRepository.save(entity),
                            ExamSubjectResponse.class));
        }

        return responses;
    }

    // ================= GET SUBJECTS =================

    @Override
    @Transactional(readOnly = true)
    public List<ExamSubjectResponse> getSubjectsByExamAndClass(
            String schoolId,
            String examId,
            String classId) {

        return examSubjectRepository
                .findBySchoolIdAndExamIdAndClassIdAndStatus(
                        schoolId.trim().toUpperCase(),
                        examId.trim().toUpperCase(),
                        classId.trim().toUpperCase(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(e -> modelMapper.map(e, ExamSubjectResponse.class))
                .collect(Collectors.toList());
    }

    // ================= UPDATE MAX MARKS =================

    @Override
    public ExamSubjectResponse updateMaxMarks(
            String schoolId,
            String examId,
            String classId,
            String subjectId,
            Integer maxMarks) {

        if (maxMarks == null || maxMarks <= 0) {
            throw new InvalidRequestException(
                    "Max marks must be greater than 0");
        }

        ExamSubjectEntity entity =
                examSubjectRepository
                        .findBySchoolIdAndExamIdAndClassIdAndSubjectId(
                                schoolId.trim().toUpperCase(),
                                examId.trim().toUpperCase(),
                                classId.trim().toUpperCase(),
                                subjectId.trim().toUpperCase())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Exam-Subject mapping not found"));

        if (entity.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Cannot update INACTIVE subject");
        }

        entity.setMaxMarks(maxMarks);
        entity.setUpdatedBy("SYSTEM");

        return modelMapper.map(
                examSubjectRepository.save(entity),
                ExamSubjectResponse.class);
    }

    // ================= CHANGE STATUS =================

    @Override
    public String changeStatus(
            String schoolId,
            String examId,
            String classId,
            String subjectId) {

        try {
            ExamSubjectEntity entity =
                    examSubjectRepository
                            .findBySchoolIdAndExamIdAndClassIdAndSubjectId(
                                    schoolId.trim().toUpperCase(),
                                    examId.trim().toUpperCase(),
                                    classId.trim().toUpperCase(),
                                    subjectId.trim().toUpperCase())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Exam-Subject mapping not found"));

            entity.setStatus(
                    entity.getStatus() == RecordStatus.ACTIVE
                            ? RecordStatus.INACTIVE
                            : RecordStatus.ACTIVE);

            entity.setUpdatedBy("SYSTEM");
            examSubjectRepository.save(entity);

            return "SUCCESS";

        } catch (Exception ex) {
            return "FAILED";
        }
    }

    // ================= HELPERS =================

    private void normalize(ExamSubjectRequest request) {
        request.setSchoolId(request.getSchoolId().trim().toUpperCase());
        request.setExamId(request.getExamId().trim().toUpperCase());
        request.setClassId(request.getClassId().trim().toUpperCase());

        request.getSubjects().forEach(s ->
                s.setSubjectId(s.getSubjectId().trim().toUpperCase()));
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
