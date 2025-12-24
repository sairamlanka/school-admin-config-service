package com.school_admin_config_service.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.school_admin_config_service.dto.LeavePolicyRequest;
import com.school_admin_config_service.dto.LeavePolicyResponse;
import com.school_admin_config_service.dto.SchoolResponse;
import com.school_admin_config_service.entity.LeavePolicyEntity;
import com.school_admin_config_service.enums.RecordStatus;
import com.school_admin_config_service.exception.DuplicateResourceException;
import com.school_admin_config_service.exception.InvalidRequestException;
import com.school_admin_config_service.exception.ResourceNotFoundException;
import com.school_admin_config_service.repository.LeavePolicyRepository;
import com.school_admin_config_service.service.LeavePolicyService;

@Service
@Transactional
public class LeavePolicyServiceImpl implements LeavePolicyService {

    private final LeavePolicyRepository leavePolicyRepository;
    private final SchoolWebClient schoolWebClient;
    private final ModelMapper modelMapper;

    public LeavePolicyServiceImpl(
            LeavePolicyRepository leavePolicyRepository,
            SchoolWebClient schoolWebClient,
            ModelMapper modelMapper) {

        this.leavePolicyRepository = leavePolicyRepository;
        this.schoolWebClient = schoolWebClient;
        this.modelMapper = modelMapper;
    }

    // ================= CREATE =================

    @Override
    public LeavePolicyResponse create(LeavePolicyRequest request) {

        normalize(request);
        validateSchoolIsActive(request.getSchoolId());

        String leaveCode =
                generateLeaveCode(
                        request.getSchoolId(),
                        request.getLeaveName());

        leavePolicyRepository
                .findBySchoolIdAndLeaveCode(
                        request.getSchoolId(), leaveCode)
                .ifPresent(existing -> {
                    if (existing.getStatus() == RecordStatus.ACTIVE) {
                        throw new DuplicateResourceException(
                                "Leave policy already exists: " + leaveCode);
                    }
                    // Reactivate inactive policy
                    existing.setLeaveName(request.getLeaveName());
                    existing.setAnnualLimit(request.getAnnualLimit());
                    existing.setStatus(RecordStatus.ACTIVE);
                    existing.setUpdatedBy("SYSTEM");
                    leavePolicyRepository.save(existing);

                    throw new InvalidRequestException(
                            "Leave policy was inactive and reactivated");
                });

        LeavePolicyEntity entity =
                LeavePolicyEntity.builder()
                        .schoolId(request.getSchoolId())
                        .leaveCode(leaveCode)
                        .leaveName(request.getLeaveName())
                        .annualLimit(request.getAnnualLimit())
                        .status(RecordStatus.ACTIVE)
                        .build();

        entity.setCreatedBy("SYSTEM");

        return modelMapper.map(
                leavePolicyRepository.save(entity),
                LeavePolicyResponse.class);
    }

    // ================= GET BY CODE =================

    @Override
    @Transactional(readOnly = true)
    public LeavePolicyResponse getBySchoolAndLeaveCode(
            String schoolId, String leaveCode) {

        LeavePolicyEntity entity =
                leavePolicyRepository
                        .findBySchoolIdAndLeaveCode(
                                schoolId.trim().toUpperCase(),
                                leaveCode.trim().toUpperCase())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Leave policy not found"));

        if (entity.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Leave policy is INACTIVE");
        }

        return modelMapper.map(entity, LeavePolicyResponse.class);
    }

    // ================= GET ALL =================

    @Override
    @Transactional(readOnly = true)
    public List<LeavePolicyResponse> getAllBySchool(String schoolId) {

        return leavePolicyRepository
                .findBySchoolIdAndStatus(
                        schoolId.trim().toUpperCase(),
                        RecordStatus.ACTIVE)
                .stream()
                .map(e -> modelMapper.map(e, LeavePolicyResponse.class))
                .collect(Collectors.toList());
    }

    // ================= UPDATE =================

    @Override
    public LeavePolicyResponse update(
            String schoolId,
            String leaveCode,
            LeavePolicyRequest request) {

        normalize(request);

        LeavePolicyEntity entity =
                leavePolicyRepository
                        .findBySchoolIdAndLeaveCode(
                                schoolId.trim().toUpperCase(),
                                leaveCode.trim().toUpperCase())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Leave policy not found"));

        if (entity.getStatus() != RecordStatus.ACTIVE) {
            throw new InvalidRequestException(
                    "Cannot update INACTIVE leave policy");
        }

        // Immutable business keys
        if (!entity.getSchoolId().equals(request.getSchoolId()) || !entity.getLeaveName().equals(request.getLeaveName()) ) {
            throw new InvalidRequestException(
                    "SchoolId and Leave name cannot be changed");
        }
        entity.setAnnualLimit(request.getAnnualLimit());
        entity.setUpdatedBy("SYSTEM");

        return modelMapper.map(
                leavePolicyRepository.save(entity),
                LeavePolicyResponse.class);
    }

    // ================= DELETE (SOFT) =================

    @Override
    public String delete(String schoolId, String leaveCode) {

        try {
            LeavePolicyEntity entity =
                    leavePolicyRepository
                            .findBySchoolIdAndLeaveCode(
                                    schoolId.trim().toUpperCase(),
                                    leaveCode.trim().toUpperCase())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Leave policy not found"));

            if (entity.getStatus() == RecordStatus.INACTIVE) {
                throw new InvalidRequestException(
                        "Leave policy already INACTIVE");
            }

            entity.setStatus(RecordStatus.INACTIVE);
            entity.setUpdatedBy("SYSTEM");
            leavePolicyRepository.save(entity);

            return "SUCCESS";

        } catch (Exception e) {
            return "FAILED";
        }
    }

    // ================= CHANGE STATUS =================

    @Override
    public String changeStatus(String schoolId, String leaveCode) {

        try {
            LeavePolicyEntity entity =
                    leavePolicyRepository
                            .findBySchoolIdAndLeaveCode(
                                    schoolId.trim().toUpperCase(),
                                    leaveCode.trim().toUpperCase())
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Leave policy not found"));

            entity.setStatus(
                    entity.getStatus() == RecordStatus.ACTIVE
                            ? RecordStatus.INACTIVE
                            : RecordStatus.ACTIVE);

            entity.setUpdatedBy("SYSTEM");
            leavePolicyRepository.save(entity);

            return "SUCCESS";

        } catch (Exception e) {
            return "FAILED";
        }
    }

    // ================= HELPERS =================

    private void normalize(LeavePolicyRequest request) {
        request.setSchoolId(request.getSchoolId().trim().toUpperCase());
        request.setLeaveName(request.getLeaveName().trim());
    }

    private String generateLeaveCode(
            String schoolId, String leaveName) {

        String schoolPart = schoolId.substring(0, 3).toUpperCase();

        String leavePart =
                leaveName
                        .replaceAll("\\s+", "")
                        .toUpperCase();

        if (leavePart.length() > 4) {
            leavePart = leavePart.substring(0, 4);
        }

        return schoolPart + "-" + leavePart;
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
