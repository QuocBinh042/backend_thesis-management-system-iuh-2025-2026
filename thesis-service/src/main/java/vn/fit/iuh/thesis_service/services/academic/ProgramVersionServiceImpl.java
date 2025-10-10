package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.dtos.request.academic.ProgramVersionRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionListResponse;
import vn.fit.iuh.thesis_service.mappers.academic.ProgramVersionMapper;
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
@Service
@RequiredArgsConstructor
public class ProgramVersionServiceImpl implements ProgramVersionService {
    private final ProgramVersionRepository programVersionRepository;
    private final ProgramVersionMapper programVersionMapper;
    private final PaginationService paginationService;
    private final SupervisorConstraintService supervisorConstraintService;

    @Override
    public ProgramVersionResponse create(ProgramVersionRequest request) {
        if (programVersionRepository.existsByNameAndProgramId(request.getName(), request.getProgramId())) {
            throw new IllegalArgumentException("Program version name already exists for this program");
        }
        ProgramVersion entity = programVersionMapper.toEntity(request);
        entity.setSupervisorConstraintId(request.getSupervisorConstraintId());
        return programVersionMapper.toResponse(programVersionRepository.save(entity));
    }

    @Override
    public ProgramVersionResponse update(String id, ProgramVersionRequest request) {
        ProgramVersion entity = programVersionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProgramVersion not found"));
        ProgramVersion updated = programVersionMapper.toEntity(request);
        updated.setId(id);
        updated.setSupervisorConstraintId(request.getSupervisorConstraintId());
        return programVersionMapper.toResponse(programVersionRepository.save(updated));
    }

    @Override
    public void delete(String id) {
        if (!programVersionRepository.existsById(id)) {
            throw new RuntimeException("ProgramVersion not found");
        }
        programVersionRepository.deleteById(id);
    }

    @Override
    public ProgramVersionResponse findById(String id) {
        ProgramVersion programVersion = programVersionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProgramVersion not found"));
        
        ProgramVersionResponse response = programVersionMapper.toResponse(programVersion);
        populateSupervisorConstraint(programVersion, response);
        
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
    public PaginationResponse<ProgramVersionListResponse> findByProgramId(String programId, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ProgramVersion> programVersionPage = programVersionRepository.findByProgramId(programId, pageable);
        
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
            populateSupervisorConstraint(programVersion, response);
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

    private void populateSupervisorConstraint(ProgramVersion programVersion, ProgramVersionResponse response) {
        if (programVersion.getSupervisorConstraintId() != null && !programVersion.getSupervisorConstraintId().isEmpty()) {
            var supervisorConstraint = supervisorConstraintService.findById(programVersion.getSupervisorConstraintId());
            if (supervisorConstraint != null) {
                response.setSupervisorConstraint(supervisorConstraint);
            }
        }
    }
} 