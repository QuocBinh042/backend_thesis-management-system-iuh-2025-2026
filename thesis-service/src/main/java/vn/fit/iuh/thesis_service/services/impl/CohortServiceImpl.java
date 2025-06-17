package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Cohort;
import vn.fit.iuh.thesis_service.dtos.request.CohortFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.request.CohortRequest;
import vn.fit.iuh.thesis_service.dtos.response.CohortFindByNameResponse;
import vn.fit.iuh.thesis_service.dtos.response.CohortResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.mappers.CohortMapper;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;
import vn.fit.iuh.thesis_service.services.CohortService;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortServiceImpl.java
 * @date 6/8/2025 4:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class CohortServiceImpl implements CohortService {
    private final CohortRepository cohortRepository;
    private final CohortMapper cohortMapper;
    private final PaginationService paginationService;

    @Override
    public CohortResponse create(CohortRequest request) {
        Cohort entity = cohortMapper.toEntity(request);
        return cohortMapper.toResponse(cohortRepository.save(entity));
    }

    @Override
    public CohortResponse update(String id, CohortRequest request) {
        Cohort entity = cohortRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cohort not found"));
        Cohort updated = cohortMapper.toEntity(request);
        updated.setId(id);
        return cohortMapper.toResponse(cohortRepository.save(updated));
    }

    @Override
    public void delete(String id) {
        cohortRepository.deleteById(id);
    }

    @Override
    public CohortResponse findById(String id) {
        return cohortRepository.findById(id)
                .map(cohortMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Cohort not found"));
    }

    @Override
    public PaginationResponse<CohortResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CohortResponse> cohortPage = cohortRepository.findAll(pageable)
                .map(cohortMapper::toResponse);
        return paginationService.paginate(cohortPage);
    }

    @Override
    public PaginationResponse<CohortResponse> findByProgramVersionId(String programVersionId, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CohortResponse> cohortPage = cohortRepository.findByProgramVersionId(programVersionId, pageable)
                .map(cohortMapper::toResponse);
        return paginationService.paginate(cohortPage);
    }

    @Override
    public PaginationResponse<CohortResponse> findByIntakeYear(Integer intakeYear, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CohortResponse> cohortPage = cohortRepository.findByIntakeYear(intakeYear, pageable)
                .map(cohortMapper::toResponse);
        return paginationService.paginate(cohortPage);
    }

    @Override
    public CohortFindByNameResponse findByName(CohortFindByNameRequest request) {
        Optional<Cohort> cohortOptional = cohortRepository.findByName(request.getName());
        if (cohortOptional.isPresent()) {
            Cohort cohort = cohortOptional.get();
            return cohortMapper.toResponseFindByName(cohort);
        } else {
            throw new RuntimeException("Cohort not found with name: " + request.getName());
        }
    }
} 