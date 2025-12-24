package com.school_admin_config_service.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.school_admin_config_service.dto.FeePlanRequest;
import com.school_admin_config_service.dto.FeePlanResponse;
import com.school_admin_config_service.dto.SchoolResponse;
import com.school_admin_config_service.entity.FeePlanEntity;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.exception.DuplicateResourceException;
import com.school_admin_config_service.exception.InvalidRequestException;
import com.school_admin_config_service.exception.ResourceNotFoundException;
import com.school_admin_config_service.repository.FeePlanRepository;
import com.school_admin_config_service.service.FeePlanService;

@Service
@Transactional
public class FeePlanServiceImpl implements FeePlanService {

    private final FeePlanRepository feePlanRepository;
    private final SchoolWebClient schoolWebClient;
    private final ModelMapper modelMapper;

    public FeePlanServiceImpl(
            FeePlanRepository feePlanRepository,
            SchoolWebClient schoolWebClient,
            ModelMapper modelMapper) {

        this.feePlanRepository = feePlanRepository;
        this.schoolWebClient = schoolWebClient;
        this.modelMapper = modelMapper;
    }

    // ================= CREATE =================

    @Override
    public FeePlanResponse create(FeePlanRequest request) {

        normalize(request);
        validateSchoolIsActive(request.getSchoolId());

        String planCode =
                generatePlanCode(
                        request.getSchoolId(),
                        request.getPlanName());

        feePlanRepository
            .findBySchoolIdAndPlanCode(
                    request.getSchoolId(), planCode)
            .ifPresent(existing -> {
                if (existing.getStatus() == RecordStatus.ACTIVE) {
                    throw new DuplicateResourceException(
                            "Fee plan already exists: " + planCode);
                }
                // Reactivate
                existing.setPlanName(request.getPlanName());
                existing.setInstallments(request.getInstallments());
                existing.setStatus(RecordStatus.ACTIVE);
                existing.setUpdatedBy("SYSTEM");
                feePlanRepository.save(existing);
                throw new InvalidRequestException(
                        "Fee plan was inactive and reactivated");
            });

        FeePlanEntity entity =
                FeePlanEntity.builder()
                        .schoolId(request.getSchoolId())
                        .planCode(planCode)
                        .planName(request.getPlanName())
                        .installments(request.getInstallments())
                        .status(RecordStatus.ACTIVE)
                        .build();

        entity.setCreatedBy("SYSTEM");

        return modelMapper.map(
                feePlanRepository.save(entity),
                FeePlanResponse.class);
    }


    // ================= GET BY CODE =================

    @Override
    @Transactional(readOnly = true)
    public FeePlanResponse getBySchoolAndPlanCode(
            String schoolId, String planCode) {

        FeePlanEntity entity =
                feePlanRepository
                        .findBySchoolIdAndPlanCode(
                                schoolId.trim().toUpperCase(),
                                planCode.trim().toUpperCase())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Fee plan not found"));

        if (entity.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Fee plan is INACTIVE");
        }

        return modelMapper.map(entity, FeePlanResponse.class);
    }

    // ================= GET ALL =================

    @Override
    @Transactional(readOnly = true)
    public List<FeePlanResponse> getAllBySchool(String schoolId) {

        return feePlanRepository
                .findBySchoolIdAndStatus(
                        schoolId.trim().toUpperCase(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(e -> modelMapper.map(e, FeePlanResponse.class))
                .collect(Collectors.toList());
    }

    // ================= UPDATE =================

    @Override
    public FeePlanResponse update(
            String schoolId,
            String planCode,
            FeePlanRequest request) {

        normalize(request);

        FeePlanEntity entity =
                feePlanRepository
                        .findBySchoolIdAndPlanCode(
                                schoolId.trim().toUpperCase(),
                                planCode.trim().toUpperCase())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Fee plan not found"));

        if (entity.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Cannot update INACTIVE fee plan");
        }

        // Immutable fields protection
        if (!entity.getSchoolId().equals(request.getSchoolId())
                || !entity.getPlanName().equals(request.getPlanName())) {

            throw new InvalidRequestException(
                    "SchoolId or PlanName cannot be changed");
        }

        entity.setInstallments(request.getInstallments());
        entity.setUpdatedBy("SYSTEM");

        return modelMapper.map(
                feePlanRepository.save(entity),
                FeePlanResponse.class);
    }

    // ================= DELETE (SOFT) =================

    @Override
    public String delete(String schoolId, String planCode) {

        try {
            FeePlanEntity entity =
                    feePlanRepository
                            .findBySchoolIdAndPlanCode(
                                    schoolId.trim().toUpperCase(),
                                    planCode.trim().toUpperCase())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Fee plan not found"));

            if (entity.getStatus() == RecordStatus.INACTIVE) {
                throw new InvalidRequestException(
                        "Fee plan already INACTIVE");
            }

            entity.setStatus(RecordStatus.INACTIVE);
            entity.setUpdatedBy("SYSTEM");

            feePlanRepository.save(entity);
            return "SUCCESS";

        } catch (Exception e) {
            return "FAILED";
        }
    }

    // ================= CHANGE STATUS =================

    @Override
    public String changeStatus(String schoolId, String planCode) {

        try {
            FeePlanEntity entity =
                    feePlanRepository
                            .findBySchoolIdAndPlanCode(
                                    schoolId.trim().toUpperCase(),
                                    planCode.trim().toUpperCase())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Fee plan not found"));

            entity.setStatus(
                    entity.getStatus() == RecordStatus.ACTIVE
                            ? RecordStatus.INACTIVE
                            : RecordStatus.ACTIVE);

            entity.setUpdatedBy("SYSTEM");
            feePlanRepository.save(entity);

            return "SUCCESS";

        } catch (Exception e) {
            return "FAILED";
        }
    }

    // ================= HELPERS =================

    private void normalize(FeePlanRequest request) {
        request.setSchoolId(request.getSchoolId().trim().toUpperCase());
        request.setPlanName(request.getPlanName().trim());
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
    
    private String generatePlanCode(String schoolId, String planName) {

        String schoolPart =
                schoolId.substring(0, 3).toUpperCase();

        String planPart =
                planName
                    .replaceAll("\\s+", "") // remove spaces
                    .toUpperCase();

        if (planPart.length() > 3) {
            planPart = planPart.substring(0, 3);
        }

        return schoolPart + "-" + planPart;
    }

}
