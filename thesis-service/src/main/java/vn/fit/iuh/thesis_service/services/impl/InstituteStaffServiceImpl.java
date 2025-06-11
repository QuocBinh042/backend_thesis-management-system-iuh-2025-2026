package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.InstituteStaff;
import vn.fit.iuh.thesis_service.dtos.request.InstituteStaffRequest;
import vn.fit.iuh.thesis_service.dtos.response.InstituteStaffResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.InstituteStaffMapper;
import vn.fit.iuh.thesis_service.repositories.InstituteStaffRepository;
import vn.fit.iuh.thesis_service.services.InstituteStaffService;
import vn.fit.iuh.thesis_service.services.PaginationService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstituteStaffServiceImpl.java
 * @date 6/11/2025 3:07 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InstituteStaffServiceImpl implements InstituteStaffService {
    private final InstituteStaffRepository instituteStaffRepository;
    private final InstituteStaffMapper instituteStaffMapper;
    private final PaginationService paginationService;

    @Override
    public InstituteStaffResponse create(InstituteStaffRequest request) {
        log.info("Creating new institute staff with userId: {}", request.getUserId());
        
        // Check if staff with userId already exists
        if (instituteStaffRepository.findByUserId(request.getUserId()) != null) {
            throw new IllegalArgumentException("Institute staff with userId " + request.getUserId() + " already exists");
        }

        InstituteStaff staff = instituteStaffMapper.toEntity(request);
        staff = instituteStaffRepository.save(staff);
        
        return instituteStaffMapper.toResponse(staff);
    }

    @Override
    public InstituteStaffResponse update(String id, InstituteStaffRequest request) {
        log.info("Updating institute staff with id: {}", id);
        
        InstituteStaff staff = instituteStaffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Institute staff", "id", id));

        // Check if new userId is already taken by another staff
        InstituteStaff existingWithUserId = instituteStaffRepository.findByUserId(request.getUserId());
        if (existingWithUserId != null && !existingWithUserId.getId().equals(id)) {
            throw new IllegalArgumentException("Institute staff with userId " + request.getUserId() + " already exists");
        }

        instituteStaffMapper.updateEntity(staff, request);
        staff = instituteStaffRepository.save(staff);
        
        return instituteStaffMapper.toResponse(staff);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting institute staff with id: {}", id);
        
        if (!instituteStaffRepository.existsById(id)) {
            throw new ResourceNotFoundException("Institute staff", "id", id);
        }
        
        instituteStaffRepository.deleteById(id);
    }

    @Override
    public InstituteStaffResponse findById(String id) {
        log.info("Finding institute staff with id: {}", id);
        
        InstituteStaff staff = instituteStaffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Institute staff", "id", id));
        
        return instituteStaffMapper.toResponse(staff);
    }

    @Override
    public InstituteStaffResponse findByUserId(String userId) {
        log.info("Finding institute staff with userId: {}", userId);
        
        InstituteStaff staff = instituteStaffRepository.findByUserId(userId);
        if (staff == null) {
            throw new ResourceNotFoundException("Institute staff", "userId", userId);
        }
        
        return instituteStaffMapper.toResponse(staff);
    }

    @Override
    public PaginationResponse<InstituteStaffResponse> findAll(int page, int pageSize) {
        log.info("Finding all institute staff with page: {}, size: {}", page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<InstituteStaff> staff = instituteStaffRepository.findAll(pageable);
        return paginationService.paginate(staff.map(instituteStaffMapper::toResponse));
    }

    @Override
    public PaginationResponse<InstituteStaffResponse> findByInstituteName(String instituteName, int page, int pageSize) {
        log.info("Finding institute staff for institute: {} with page: {}, size: {}", instituteName, page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<InstituteStaff> staff = instituteStaffRepository.findByInstituteName(instituteName, pageable);
        return paginationService.paginate(staff.map(instituteStaffMapper::toResponse));
    }
}
