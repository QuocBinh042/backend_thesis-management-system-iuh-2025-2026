package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Supervisor;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.SupervisorMapper;
import vn.fit.iuh.thesis_service.repositories.SupervisorRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.SupervisorService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorServiceImpl.java
 * @date 6/11/2025 3:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupervisorServiceImpl implements SupervisorService {
    private final SupervisorRepository supervisorRepository;
    private final SupervisorMapper supervisorMapper;
    private final PaginationService paginationService;

    @Override
    public SupervisorResponse create(SupervisorRequest request) {
        log.info("Creating new supervisor with userId: {}", request.getUserId());
        
        // Check if supervisor with userId already exists
        if (supervisorRepository.findByUserId(request.getUserId()) != null) {
            throw new IllegalArgumentException("Supervisor with userId " + request.getUserId() + " already exists");
        }

        Supervisor supervisor = supervisorMapper.toEntity(request);
        supervisor = supervisorRepository.save(supervisor);
        
        return supervisorMapper.toResponse(supervisor);
    }

    @Override
    public SupervisorResponse update(String id, SupervisorRequest request) {
        log.info("Updating supervisor with id: {}", id);
        
        Supervisor supervisor = supervisorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor", "id", id));

        // Check if new userId is already taken by another supervisor
        Supervisor existingWithUserId = supervisorRepository.findByUserId(request.getUserId());
        if (existingWithUserId != null && !existingWithUserId.getId().equals(id)) {
            throw new IllegalArgumentException("Supervisor with userId " + request.getUserId() + " already exists");
        }

        supervisorMapper.updateEntity(supervisor, request);
        supervisor = supervisorRepository.save(supervisor);
        
        return supervisorMapper.toResponse(supervisor);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting supervisor with id: {}", id);
        
        if (!supervisorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Supervisor", "id", id);
        }
        
        supervisorRepository.deleteById(id);
    }

    @Override
    public SupervisorResponse findById(String id) {
        log.info("Finding supervisor with id: {}", id);
        
        Supervisor supervisor = supervisorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor", "id", id));
        
        return supervisorMapper.toResponse(supervisor);
    }

    @Override
    public SupervisorResponse findByUserId(String userId) {
        log.info("Finding supervisor with userId: {}", userId);
        
        Supervisor supervisor = supervisorRepository.findByUserId(userId);
        if (supervisor == null) {
            throw new ResourceNotFoundException("Supervisor", "userId", userId);
        }
        
        return supervisorMapper.toResponse(supervisor);
    }

    @Override
    public PaginationResponse<SupervisorResponse> findAll(int page, int pageSize) {
        log.info("Finding all supervisors with page: {}, size: {}", page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Supervisor> supervisors = supervisorRepository.findAll(pageable);
        return paginationService.paginate(supervisors.map(supervisorMapper::toResponse));
    }

    @Override
    public PaginationResponse<SupervisorResponse> findByDepartmentId(String departmentId, int page, int pageSize) {
        log.info("Finding supervisors for department: {} with page: {}, size: {}", departmentId, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Supervisor> supervisors = supervisorRepository.findByDepartmentId(departmentId, pageable);
        return paginationService.paginate(supervisors.map(supervisorMapper::toResponse));
    }

    @Override
    public PaginationResponse<SupervisorResponse> findByMajorId(String majorId, int page, int pageSize) {
        log.info("Finding supervisors for major: {} with page: {}, size: {}", majorId, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Supervisor> supervisors = supervisorRepository.findByMajorId(majorId, pageable);
        return paginationService.paginate(supervisors.map(supervisorMapper::toResponse));
    }

    @Override
    public PaginationResponse<SupervisorResponse> findByIsInternal(Boolean isInternal, int page, int pageSize) {
        log.info("Finding supervisors with isInternal: {} with page: {}, size: {}", isInternal, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Supervisor> supervisors = supervisorRepository.findByIsInternal(isInternal, pageable);
        return paginationService.paginate(supervisors.map(supervisorMapper::toResponse));
    }

    @Override
    public PaginationResponse<SupervisorResponse> findByIsApproved(Boolean isApproved, int page, int pageSize) {
        log.info("Finding supervisors with isApproved: {} with page: {}, size: {}", isApproved, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<Supervisor> supervisors = supervisorRepository.findByIsApproved(isApproved, pageable);
        return paginationService.paginate(supervisors.map(supervisorMapper::toResponse));
    }
}
