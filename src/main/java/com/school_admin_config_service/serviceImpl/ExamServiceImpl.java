package com.school_admin_config_service.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.school_admin_config_service.dto.ExamRequest;
import com.school_admin_config_service.dto.ExamResponse;
import com.school_admin_config_service.dto.SchoolResponse;
import com.school_admin_config_service.entity.ExamEntity;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.exception.DuplicateResourceException;
import com.school_admin_config_service.exception.InvalidRequestException;
import com.school_admin_config_service.exception.ResourceNotFoundException;
import com.school_admin_config_service.repository.ExamRepository;
import com.school_admin_config_service.service.ExamService;

@Service
@Transactional
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final ModelMapper modelMapper;
    private final SchoolWebClient schoolWebClient;

    public ExamServiceImpl(ExamRepository examRepository,
                           ModelMapper modelMapper, 
                           SchoolWebClient schoolWebClient) {
        this.examRepository = examRepository;
        this.modelMapper = modelMapper;
        this.schoolWebClient = schoolWebClient;
    }

    // ================= CREATE =================

    @Override
    public ExamResponse create(ExamRequest request) {

        normalize(request);
        
        validateSchoolIsActive(request.getSchoolId());

        // 1️⃣ Date validation
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new InvalidRequestException(
                    "Exam startDate cannot be after endDate");
        }

        // 2️⃣ Duplicate check (examName + academicYear)
        examRepository
                .findBySchoolIdAndExamNameAndAcademicYear(
                        request.getSchoolId(),
                        request.getExamName(),
                        request.getAcademicYear()
                )
                .ifPresent(existing -> {
                    if (existing.getStatus() == RecordStatus.ACTIVE) {
                        throw new DuplicateResourceException(
                                "Exam already exists for academic year "
                                        + request.getAcademicYear());
                    } else {
                        throw new InvalidRequestException(
                                "Exam exists but is INACTIVE. Please reactivate it.");
                    }
                });

        // 3️⃣ Generate examId
        String examId = generateExamId(
                request.getSchoolId(),
                request.getExamName()
        );

        // 4️⃣ Persist
        ExamEntity entity = modelMapper.map(request, ExamEntity.class);
        entity.setExamId(examId);
        entity.setStatus(RecordStatus.ACTIVE);
        entity.setCreatedBy("SYSTEM"); // later from JWT

        return modelMapper.map(
                examRepository.save(entity),
                ExamResponse.class
        );
    }

    // ================= GET SPECIFIC =================

    @Override
    @Transactional(readOnly = true)
    public ExamResponse getBySchoolAndExamId(
            String schoolId, String examId) {

        ExamEntity entity =
                examRepository.findBySchoolIdAndExamId(
                        schoolId.trim().toUpperCase(),
                        examId.trim().toUpperCase()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Exam not found"));

        return modelMapper.map(entity, ExamResponse.class);
    }

    // ================= GET ALL BY SCHOOL =================

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getAllBySchool(String schoolId) {

        return examRepository
                .findBySchoolIdAndStatus(
                        schoolId.trim().toUpperCase(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(entity ->
                        modelMapper.map(entity, ExamResponse.class))
                .collect(Collectors.toList());
    }

    // ================= GET ALL BY SCHOOL & YEAR =================

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getAllBySchoolAndAcademicYear(
            String schoolId, String academicYear) {

        return examRepository
                .findBySchoolIdAndAcademicYearAndStatus(
                        schoolId.trim().toUpperCase(),
                        academicYear.trim(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(entity ->
                        modelMapper.map(entity, ExamResponse.class))
                .collect(Collectors.toList());
    }

    // ================= UPDATE =================

    @Override
    public ExamResponse update(
            String schoolId,
            String examId,
            ExamRequest request) {

        normalize(request);

        ExamEntity existing =
                examRepository.findBySchoolIdAndExamId(
                        schoolId.trim().toUpperCase(),
                        examId.trim().toUpperCase()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Exam not found"));

        // 1️⃣ Immutability checks
        if (!existing.getSchoolId().equals(request.getSchoolId())) {
            throw new InvalidRequestException(
                    "SchoolId cannot be changed for an exam");
        }

        if (!existing.getAcademicYear().equals(request.getAcademicYear())) {
            throw new InvalidRequestException(
                    "Academic year cannot be changed for an exam");
        }

        // 2️⃣ Status check
        if (existing.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Only ACTIVE exam can be updated");
        }

        // 3️⃣ Date validation
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new InvalidRequestException(
                    "Exam startDate cannot be after endDate");
        }

        // 4️⃣ Update allowed fields only
        existing.setExamName(request.getExamName());
        existing.setStartDate(request.getStartDate());
        existing.setEndDate(request.getEndDate());
        existing.setUpdatedBy("SYSTEM");

        return modelMapper.map(
                examRepository.save(existing),
                ExamResponse.class
        );
    }

    // ================= DELETE (SOFT) =================

    @Override
    public String delete(String schoolId, String examId) {

        try {
            ExamEntity entity =
                    examRepository.findBySchoolIdAndExamId(
                            schoolId.trim().toUpperCase(),
                            examId.trim().toUpperCase()
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Exam not found"));

            if (entity.getStatus() == RecordStatus.INACTIVE) {
                throw new InvalidRequestException(
                        "Exam already inactive");
            }

            entity.setStatus(RecordStatus.INACTIVE);
            entity.setUpdatedBy("SYSTEM");

            examRepository.save(entity);

            return "SUCCESS";

        } catch (Exception ex) {
            // log.error("Exam delete failed", ex);
            return "FAILED";
        }
    }
    
    @Override
    public String changeStatus(
            String schoolId,
            String examId,
            RecordStatus targetStatus) {

        try {
            schoolId = schoolId.trim().toUpperCase();
            examId = examId.trim().toUpperCase();

            // 1️⃣ Validate school (safe side)
            validateSchoolIsActive(schoolId);

            // 2️⃣ Fetch exam
            ExamEntity exam =
                    examRepository.findBySchoolIdAndExamId(schoolId, examId)
                            .orElseThrow(() ->
                                    new ResourceNotFoundException("Exam not found"));

            // 3️⃣ Validate current status
            if (exam.getStatus() == targetStatus) {
                throw new InvalidRequestException(
                        "Exam already in status: " + targetStatus);
            }

            // 4️⃣ Update status
            exam.setStatus(targetStatus);
            exam.setUpdatedBy("SYSTEM"); // later from JWT

            examRepository.save(exam);

            return "SUCCESS";

        } catch (Exception ex) {
            // log.error("Exam status change failed", ex);
            return "FAILED";
        }
    }

    // ================= HELPERS =================

    private void normalize(ExamRequest request) {
        request.setSchoolId(request.getSchoolId().trim().toUpperCase());
        request.setExamName(request.getExamName().trim().toUpperCase());
        request.setAcademicYear(request.getAcademicYear().trim());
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
     * examId = schoolId(first 3) + "-" + examName(first 3)
     * Example: VNK-QUA
     */
    private String generateExamId(String schoolId, String examName) {

        String schoolPart = schoolId.substring(0, 3).toUpperCase();

        String examPart = examName.toUpperCase();
        if (examPart.length() > 3) {
            examPart = examPart.substring(0, 3);
        }

        while (examPart.length() < 3) {
            examPart = examPart + "X";
        }

        return schoolPart + "-" + examPart;
    }
}
