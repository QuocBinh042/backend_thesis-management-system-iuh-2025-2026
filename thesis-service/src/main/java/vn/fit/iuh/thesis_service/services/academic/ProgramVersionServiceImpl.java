package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramVersionRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionListResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionBasicResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.DeleteResponse;
import vn.fit.iuh.thesis_service.mappers.academic.ProgramVersionMapper;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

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
} 