package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRoleRule;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRules;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramVersionRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionListResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionBasicResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.InstructorAssignmentRulesResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeRulesResponse;
import vn.fit.iuh.thesis_service.mappers.academic.ProgramVersionMapper;
import vn.fit.iuh.thesis_service.mappers.academic.InstructorConstraintMapper;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionServiceImpl.java
 * @date 6/8/2025 4:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramVersionServiceImpl implements ProgramVersionService {
    private final ProgramVersionRepository programVersionRepository;
    private final ProgramVersionMapper programVersionMapper;
    private final PaginationService paginationService;
    private final InstructorConstraintService instructorConstraintService;
    private final InstructorConstraintMapper instructorConstraintMapper;
    private final CohortRepository cohortRepository;

    @Override
    public ProgramVersionResponse create(ProgramVersionRequest request) {
        ProgramVersion entity = programVersionMapper.toEntity(request);
        entity.setInstructorConstraintId(request.getInstructorConstraintId());
        ProgramVersion saved = programVersionRepository.save(entity);
        
        ProgramVersionResponse response = programVersionMapper.toResponse(saved);
        populateInstructorConstraint(saved, response);
        return response;
    }

    @Override
    public ProgramVersionResponse update(String id, ProgramVersionRequest request) {
        ProgramVersion existing = programVersionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProgramVersion not found"));
        ProgramVersion updated = programVersionMapper.toEntity(request);
        updated.setId(id);
        updated.setCreatedAt(existing.getCreatedAt());
        updated.setInstructorConstraintId(request.getInstructorConstraintId());
        ProgramVersion saved = programVersionRepository.save(updated);
        
        ProgramVersionResponse response = programVersionMapper.toResponse(saved);
        populateInstructorConstraint(saved, response);
        return response;
    }

    @Override
    public DeleteResponse delete(String id) {
        log.info("[DELETE-PROGRAM-VERSION] Deleting program version, id={}", id);
        
        if (id == null || id.trim().isEmpty()) {
            log.error("[DELETE-PROGRAM-VERSION] Invalid id provided, id={}", id);
            return DeleteResponse.builder()
                    .success(false)
                    .canDelete(false)
                    .message("ID phiên bản chương trình không hợp lệ")
                    .reason("Invalid program version id")
                    .build();
        }
        
        if (!programVersionRepository.existsById(id)) {
            log.error("[DELETE-PROGRAM-VERSION] Program version not found, id={}", id);
            return DeleteResponse.builder()
                    .success(false)
                    .canDelete(false)
                    .message("Không tìm thấy phiên bản chương trình")
                    .reason("ProgramVersion not found")
                    .build();
        }

        boolean isUsedByCohort = cohortRepository.existsByProgramVersionId(id);
        if (isUsedByCohort) {
            log.warn("[DELETE-PROGRAM-VERSION] Cannot delete program version, cohorts are still using it, id={}", id);
            return DeleteResponse.builder()
                    .success(false)
                    .canDelete(false)
                    .message("Không thể xóa phiên bản chương trình")
                    .reason("Vẫn còn niên khóa đang sử dụng phiên bản này")
                    .build();
        }

        try {
            programVersionRepository.deleteById(id);
            log.info("[DELETE-PROGRAM-VERSION] Successfully deleted program version, id={}", id);
            
            return DeleteResponse.builder()
                    .success(true)
                    .canDelete(true)
                    .message("Xóa phiên bản chương trình thành công")
                    .reason("")
                    .build();
        } catch (Exception e) {
            log.error("[DELETE-PROGRAM-VERSION] Failed to delete program version, id={}, error={}", id, e.getMessage());
            return DeleteResponse.builder()
                    .success(false)
                    .canDelete(false)
                    .message("Lỗi khi xóa phiên bản chương trình")
                    .reason("Database error: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public PaginationResponse<ProgramVersionBasicResponse> findByDegreeLevelWithSearch(
            String degreeLevel, String keyword, int page, int pageSize) {
        log.info("[FIND-BY-DEGREE-SEARCH] Searching program versions, degreeLevel={}, keyword={}", 
                degreeLevel, keyword);
        
        Pageable pageable = paginationService.createPageable(page, pageSize);
        DegreeLevel degreeLevelEnum = DegreeLevel.valueOf(degreeLevel);
        Page<ProgramVersion> programVersionPage;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            programVersionPage = programVersionRepository
                    .findByDegreeLevelAndKeywordContainingIgnoreCase(degreeLevelEnum, keyword.trim(), pageable);
        } else {
            programVersionPage = programVersionRepository.findByDegreeLevel(degreeLevelEnum, pageable);
        }
        
        Page<ProgramVersionBasicResponse> responsePage = programVersionPage.map(programVersionMapper::toBasicResponse);
        
        log.info("[FIND-BY-DEGREE-SEARCH] Found {} program versions", responsePage.getTotalElements());
        return paginationService.paginate(responsePage);
    }

    @Override
    public ProgramVersionResponse findById(String id) {
        log.info("[FIND-BY-ID] Finding program version by id, id={}", id);
        
        if (id == null || id.trim().isEmpty()) {
            log.error("[FIND-BY-ID] Invalid id provided, id={}", id);
            throw new IllegalArgumentException("Program version id cannot be null or empty");
        }
        
        ProgramVersion programVersion = programVersionRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[FIND-BY-ID] Program version not found, id={}", id);
                    return new RuntimeException("ProgramVersion not found");
                });
        
        ProgramVersionResponse response = programVersionMapper.toResponse(programVersion);
        populateInstructorConstraint(programVersion, response);
        
        log.info("[FIND-BY-ID] Successfully found program version, id={}, name={}", id, programVersion.getName());
        return response;
    }

    @Override
    public PaginationResponse<ProgramVersionListResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ProgramVersion> programVersionPage = programVersionRepository.findAll(pageable);
        
        Page<ProgramVersionListResponse> responsePage = programVersionPage.map(programVersion -> {
            ProgramVersionListResponse response = programVersionMapper.toListResponse(programVersion);
            return response;
        });
        
        return paginationService.paginate(responsePage);
    }


    @Override
    public PaginationResponse<ProgramVersionResponse> findActiveVersions(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ProgramVersion> programVersionPage = programVersionRepository.findByActive(true, pageable);
        
        Page<ProgramVersionResponse> responsePage = programVersionPage.map(programVersion -> {
            ProgramVersionResponse response = programVersionMapper.toResponse(programVersion);
            populateInstructorConstraint(programVersion, response);
            return response;
        });
        
        return paginationService.paginate(responsePage);
    }

    @Override
    public PaginationResponse<ProgramVersionListResponse> findByDegreeLevel(String degreeLevel, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ProgramVersion> programVersionPage = programVersionRepository
                .findByDegreeLevel(DegreeLevel.valueOf(degreeLevel), pageable);

        Page<ProgramVersionListResponse> responsePage = programVersionPage.map(programVersion -> {
            ProgramVersionListResponse response = programVersionMapper.toListResponse(programVersion);
            return response;
        });

        return paginationService.paginate(responsePage);
    }

    @Override
    public ProgramVersionResponse updateStatus(String id, boolean active) {
        log.info("[UPDATE-STATUS] Updating program version status, id={}, active={}", id, active);
        
        ProgramVersion programVersion = programVersionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProgramVersion not found"));
        
        programVersion.setActive(active);
        ProgramVersion saved = programVersionRepository.save(programVersion);
        
        ProgramVersionResponse response = programVersionMapper.toResponse(saved);
        populateInstructorConstraint(saved, response);
        
        log.info("[UPDATE-STATUS] Successfully updated program version status, id={}, active={}", id, active);
        return response;
    }

    private void populateInstructorConstraint(ProgramVersion programVersion, ProgramVersionResponse response) {
        if (programVersion.getInstructorConstraintId() != null && !programVersion.getInstructorConstraintId().isEmpty()) {
            var instructorConstraint = instructorConstraintService.findById(programVersion.getInstructorConstraintId());
            if (instructorConstraint != null) {
                response.setInstructorConstraint(instructorConstraint);
            }
        }
    }

    @Override
    public CommitteeRulesResponse getCommitteeRulesByCohort(String cohortId, StageKey stageKey, String track) {
        log.info("[GET-COMMITTEE-RULES-BY-COHORT] Getting committee rules, cohortId={}, stageKey={}, track={}", cohortId, stageKey, track);
        
        if (cohortId == null || cohortId.trim().isEmpty()) {
            log.error("[GET-COMMITTEE-RULES-BY-COHORT] Invalid cohortId, cohortId={}", cohortId);
            throw new IllegalArgumentException("Cohort id cannot be null or empty");
        }
        
        if (stageKey == null) {
            log.error("[GET-COMMITTEE-RULES-BY-COHORT] Invalid stageKey, stageKey={}", stageKey);
            throw new IllegalArgumentException("Stage key cannot be null");
        }
        
        var cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> {
                    log.error("[GET-COMMITTEE-RULES-BY-COHORT] Cohort not found, cohortId={}", cohortId);
                    return new RuntimeException("Cohort not found");
                });
        
        if (cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
            log.warn("[GET-COMMITTEE-RULES-BY-COHORT] No program version info found for cohort, cohortId={}", cohortId);
            return null;
        }
        
        String programVersionId;
        if (track != null && !track.trim().isEmpty()) {
            MasterTrack masterTrack = MasterTrack.valueOf(track);
            log.info("[GET-COMMITTEE-RULES-BY-COHORT] Filtering by track={}", masterTrack);
            
            programVersionId = cohort.getProgramVersionInfo().stream()
                    .map(info -> info.getProgramVersionId())
                    .map(id -> programVersionRepository.findById(id).orElse(null))
                    .filter(pv -> pv != null && pv.getTrack() == masterTrack)
                    .map(ProgramVersion::getId)
                    .findFirst()
                    .orElse(cohort.getProgramVersionInfo().get(0).getProgramVersionId());
            
            log.info("[GET-COMMITTEE-RULES-BY-COHORT] Found programVersionId={} for track={}", programVersionId, masterTrack);
        } else {
            programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
            log.info("[GET-COMMITTEE-RULES-BY-COHORT] No track specified, using first programVersionId={}", programVersionId);
        }
        
        ProgramVersion programVersion = programVersionRepository.findById(programVersionId)
                .orElseThrow(() -> {
                    log.error("[GET-COMMITTEE-RULES-BY-COHORT] Program version not found, programVersionId={}", programVersionId);
                    return new RuntimeException("ProgramVersion not found");
                });
        
        if (programVersion.getCommitteeRules() == null || programVersion.getCommitteeRules().isEmpty()) {
            log.warn("[GET-COMMITTEE-RULES-BY-COHORT] No committee rules found, programVersionId={}", programVersionId);
            return null;
        }
        
        CommitteeRules committeeRules = programVersion.getCommitteeRules().stream()
                .filter(rule -> rule.getStageKey() == stageKey)
                .findFirst()
                .orElse(null);
        
        if (committeeRules == null) {
            log.warn("[GET-COMMITTEE-RULES-BY-COHORT] Committee rules not found for stageKey, programVersionId={}, stageKey={}", programVersionId, stageKey);
            return null;
        }
        
        CommitteeRulesResponse response = CommitteeRulesResponse.builder()
                .stageKey(committeeRules.getStageKey())
                .minMemberCount(committeeRules.getMinMemberCount())
                .maxMemberCount(committeeRules.getMaxMemberCount())
                .note(committeeRules.getNote())
                .label(committeeRules.getLabel())
                .allowInstructorAsMember(committeeRules.getAllowInstructorAsMember())
                .roles(committeeRules.getRoles() != null ? 
                        committeeRules.getRoles().stream()
                                .map(this::mapToRoleRule)
                                .collect(Collectors.toList()) 
                        : null)
                .build();
        
        log.info("[GET-COMMITTEE-RULES-BY-COHORT] Successfully retrieved committee rules, cohortId={}, programVersionId={}, track={}, stageKey={}, minMemberCount={}, maxMemberCount={}", 
                cohortId, programVersionId, track, stageKey, response.getMinMemberCount(), response.getMaxMemberCount());
        return response;
    }
    
    private CommitteeRulesResponse.RoleRule mapToRoleRule(CommitteeRoleRule roleRule) {
        return CommitteeRulesResponse.RoleRule.builder()
                .role(roleRule.getRole())
                .memberCount(roleRule.getMemberCount())
                .externalAllowed(roleRule.isExternalAllowed())
                .externalRequired(roleRule.isExternalRequired())
                .requiredDegrees(roleRule.getRequiredDegrees())
                .build();
    }

    @Override
    public InstructorAssignmentRulesResponse getInstructorAssignmentRulesByCohort(String cohortId, String track) {
        log.info("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] Getting instructor assignment rules, cohortId={}, track={}", cohortId, track);
        
        if (cohortId == null || cohortId.trim().isEmpty()) {
            log.error("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] Invalid cohortId, cohortId={}", cohortId);
            throw new IllegalArgumentException("Cohort id cannot be null or empty");
        }
        
        var cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> {
                    log.error("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] Cohort not found, cohortId={}", cohortId);
                    return new RuntimeException("Cohort not found");
                });
        
        if (cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
            log.warn("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] No program version info found for cohort, cohortId={}", cohortId);
            return null;
        }
        
        String programVersionId;
        if (track != null && !track.trim().isEmpty()) {
            MasterTrack masterTrack = MasterTrack.valueOf(track);
            log.info("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] Filtering by track={}", masterTrack);
            
            programVersionId = cohort.getProgramVersionInfo().stream()
                    .map(info -> info.getProgramVersionId())
                    .map(id -> programVersionRepository.findById(id).orElse(null))
                    .filter(pv -> pv != null && pv.getTrack() == masterTrack)
                    .map(ProgramVersion::getId)
                    .findFirst()
                    .orElse(cohort.getProgramVersionInfo().get(0).getProgramVersionId());
            
            log.info("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] Found programVersionId={} for track={}", programVersionId, masterTrack);
        } else {
            programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();
            log.info("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] No track specified, using first programVersionId={}", programVersionId);
        }
        
        ProgramVersion programVersion = programVersionRepository.findById(programVersionId)
                .orElseThrow(() -> {
                    log.error("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] Program version not found, programVersionId={}", programVersionId);
                    return new RuntimeException("ProgramVersion not found");
                });
        
        InstructorAssignmentRulesResponse response = InstructorAssignmentRulesResponse.builder()
                .programVersionId(programVersion.getId())
                .programVersionName(programVersion.getName())
                .degreeLevel(programVersion.getDegreeLevel().name())
                .track(programVersion.getTrack() != null ? programVersion.getTrack().name() : null)
                .instructorAssignmentRule(programVersion.getInstructorAssignmentRule())
                .guidanceValues(programVersion.getGuidanceValues())
                .instructorConstraint(null)
                .build();
        
        if (programVersion.getInstructorConstraintId() != null && !programVersion.getInstructorConstraintId().isEmpty()) {
            try {
                var instructorConstraint = instructorConstraintService.findById(programVersion.getInstructorConstraintId());
                if (instructorConstraint != null) {
                    var instructorConstraintResponse = instructorConstraintMapper.toResponse(instructorConstraint);
                    response.setInstructorConstraint(instructorConstraintResponse);
                }
            } catch (Exception e) {
                log.warn("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] Failed to load instructor constraint, programVersionId={}, constraintId={}, error={}", 
                        programVersionId, programVersion.getInstructorConstraintId(), e.getMessage());
            }
        }
        
        log.info("[GET-INSTRUCTOR-ASSIGNMENT-RULES-BY-COHORT] Successfully retrieved instructor assignment rules, cohortId={}, programVersionId={}, track={}, hasAssignmentRule={}, hasGuidanceValues={}, hasConstraint={}", 
                cohortId, programVersionId, track, 
                response.getInstructorAssignmentRule() != null,
                response.getGuidanceValues() != null && !response.getGuidanceValues().isEmpty(),
                response.getInstructorConstraint() != null);
        
        return response;
    }
} 