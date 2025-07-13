package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.ProgramVersion;
import vn.fit.iuh.thesis_service.dtos.request.ProgramVersionRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.ProgramVersionResponse;
import vn.fit.iuh.thesis_service.mappers.ProgramVersionMapper;
import vn.fit.iuh.thesis_service.repositories.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.ProgramVersionService;
import vn.fit.iuh.thesis_service.services.SupervisorConstraintService;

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
    public PaginationResponse<ProgramVersionResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ProgramVersion> programVersionPage = programVersionRepository.findAll(pageable);
        
        Page<ProgramVersionResponse> responsePage = programVersionPage.map(programVersion -> {
            ProgramVersionResponse response = programVersionMapper.toResponse(programVersion);
            populateSupervisorConstraint(programVersion, response);
            return response;
        });
        
        return paginationService.paginate(responsePage);
    }

    @Override
    public PaginationResponse<ProgramVersionResponse> findByProgramId(String programId, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<ProgramVersion> programVersionPage = programVersionRepository.findByProgramId(programId, pageable);
        
        Page<ProgramVersionResponse> responsePage = programVersionPage.map(programVersion -> {
            ProgramVersionResponse response = programVersionMapper.toResponse(programVersion);
            populateSupervisorConstraint(programVersion, response);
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
    
    /**
     * Helper method to populate SupervisorConstraint object in ProgramVersionResponse
     */
    private void populateSupervisorConstraint(ProgramVersion programVersion, ProgramVersionResponse response) {
        if (programVersion.getSupervisorConstraintId() != null && !programVersion.getSupervisorConstraintId().isEmpty()) {
            var supervisorConstraint = supervisorConstraintService.findById(programVersion.getSupervisorConstraintId());
            if (supervisorConstraint != null) {
                response.setSupervisorConstraint(supervisorConstraint);
            }
        }
    }
} 