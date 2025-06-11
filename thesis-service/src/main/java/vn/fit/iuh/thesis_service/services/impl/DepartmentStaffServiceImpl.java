package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.DepartmentStaff;
import vn.fit.iuh.thesis_service.dtos.request.DepartmentStaffRequest;
import vn.fit.iuh.thesis_service.dtos.response.DepartmentStaffResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.DepartmentStaffMapper;
import vn.fit.iuh.thesis_service.repositories.DepartmentStaffRepository;
import vn.fit.iuh.thesis_service.services.DepartmentStaffService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentStaffServiceImpl.java
 * @date 6/11/2025 3:07 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentStaffServiceImpl implements DepartmentStaffService {
    private final DepartmentStaffRepository departmentStaffRepository;
    private final DepartmentStaffMapper departmentStaffMapper;

    @Override
    public DepartmentStaffResponse create(DepartmentStaffRequest request) {
        log.info("Creating new department staff with userId: {}", request.getUserId());
        
        // Check if staff with userId already exists
        if (departmentStaffRepository.findByUserId(request.getUserId()) != null) {
            throw new IllegalArgumentException("Department staff with userId " + request.getUserId() + " already exists");
        }

        DepartmentStaff staff = departmentStaffMapper.toEntity(request);
        staff = departmentStaffRepository.save(staff);
        
        return departmentStaffMapper.toResponse(staff);
    }

    @Override
    public DepartmentStaffResponse update(String id, DepartmentStaffRequest request) {
        log.info("Updating department staff with id: {}", id);
        
        DepartmentStaff staff = departmentStaffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department staff", "id", id));

        // Check if new userId is already taken by another staff
        DepartmentStaff existingWithUserId = departmentStaffRepository.findByUserId(request.getUserId());
        if (existingWithUserId != null && !existingWithUserId.getId().equals(id)) {
            throw new IllegalArgumentException("Department staff with userId " + request.getUserId() + " already exists");
        }

        departmentStaffMapper.updateEntity(staff, request);
        staff = departmentStaffRepository.save(staff);
        
        return departmentStaffMapper.toResponse(staff);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting department staff with id: {}", id);
        
        if (!departmentStaffRepository.existsById(id)) {
            throw new ResourceNotFoundException("Department staff", "id", id);
        }
        
        departmentStaffRepository.deleteById(id);
    }

    @Override
    public DepartmentStaffResponse findById(String id) {
        log.info("Finding department staff with id: {}", id);
        
        DepartmentStaff staff = departmentStaffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department staff", "id", id));
        
        return departmentStaffMapper.toResponse(staff);
    }

    @Override
    public DepartmentStaffResponse findByUserId(String userId) {
        log.info("Finding department staff with userId: {}", userId);
        
        DepartmentStaff staff = departmentStaffRepository.findByUserId(userId);
        if (staff == null) {
            throw new ResourceNotFoundException("Department staff", "userId", userId);
        }
        
        return departmentStaffMapper.toResponse(staff);
    }

    @Override
    public Page<DepartmentStaffResponse> findAll(Pageable pageable) {
        log.info("Finding all department staff with page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        
        return departmentStaffRepository.findAll(pageable)
                .map(departmentStaffMapper::toResponse);
    }

    @Override
    public Page<DepartmentStaffResponse> findByDepartmentId(String departmentId, Pageable pageable) {
        log.info("Finding department staff for department: {}", departmentId);
        
        return departmentStaffRepository.findByDepartmentId(departmentId, pageable)
                .map(departmentStaffMapper::toResponse);
    }

    @Override
    public Page<DepartmentStaffResponse> findByIsActive(Boolean isActive, Pageable pageable) {
        log.info("Finding department staff with isActive: {}", isActive);
        
        return departmentStaffRepository.findByIsActive(isActive, pageable)
                .map(departmentStaffMapper::toResponse);
    }
}
