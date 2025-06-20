package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class CohortServiceImpl implements CohortService {

    private final CohortRepository cohortRepository;
    private final CohortMapper cohortMapper;
    private final PaginationService paginationService;

    @Override
    public CohortResponse create(CohortRequest request) {
        Cohort entity = cohortMapper.toEntity(request);
        Cohort saved = cohortRepository.save(entity);
        CohortResponse response = cohortMapper.toResponse(saved);
        log.info("Created cohort with id: {}, name: {}", response.getId(), response.getName());
        return response;
    }

    @Override
    public CohortResponse update(String id, CohortRequest request) {
        Cohort entity = cohortRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cohort not found"));
        Cohort updated = cohortMapper.toEntity(request);
        updated.setId(id);
        Cohort saved = cohortRepository.save(updated);
        CohortResponse response = cohortMapper.toResponse(saved);
        log.info("Updated cohort with id: {}, name: {}", response.getId(), response.getName());
        return response;
    }

    @Override
    public void delete(String id) {
        cohortRepository.deleteById(id);
        log.info("Deleted cohort with id: {}", id);
    }

    @Override
    public CohortResponse findById(String id) {
        Cohort cohort = cohortRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cohort not found"));
        CohortResponse response = cohortMapper.toResponse(cohort);
        log.info("Found cohort with id: {}, name: {}", response.getId(), response.getName());
        return response;
    }

    @Override
    public PaginationResponse<CohortResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CohortResponse> cohortPage = cohortRepository.findAll(pageable)
                .map(cohortMapper::toResponse);
        log.info("Fetched {} cohorts (page {}, size {})", cohortPage.getTotalElements(), page, pageSize);
        return paginationService.paginate(cohortPage);
    }

    @Override
    public PaginationResponse<CohortResponse> findByIntakeYear(Integer intakeYear, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CohortResponse> cohortPage = cohortRepository.findByIntakeYear(intakeYear, pageable)
                .map(cohortMapper::toResponse);
        log.info("Found {} cohorts with intakeYear: {}", cohortPage.getTotalElements(), intakeYear);
        return paginationService.paginate(cohortPage);
    }

    @Override
    public CohortFindByNameResponse findByName(CohortFindByNameRequest request) {
        Optional<Cohort> cohortOptional = cohortRepository.findByName(request.getName());
        if (cohortOptional.isPresent()) {
            Cohort cohort = cohortOptional.get();
            CohortFindByNameResponse response = cohortMapper.toResponseFindByName(cohort);
            log.info("Found cohort with name: {}, id: {}", response.getName(), response.getId());
            return response;
        } else {
            throw new RuntimeException("Cohort not found with name: " + request.getName());
        }
    }
}