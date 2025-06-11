package vn.fit.iuh.thesis_service.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fit.iuh.thesis_service.dtos.request.DepartmentStaffRequest;
import vn.fit.iuh.thesis_service.dtos.response.DepartmentStaffResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentStaffService.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface DepartmentStaffService {
    DepartmentStaffResponse create(DepartmentStaffRequest request);
    
    DepartmentStaffResponse update(String id, DepartmentStaffRequest request);
    
    void delete(String id);
    
    DepartmentStaffResponse findById(String id);
    
    DepartmentStaffResponse findByUserId(String userId);
    
    Page<DepartmentStaffResponse> findAll(Pageable pageable);
    
    Page<DepartmentStaffResponse> findByDepartmentId(String departmentId, Pageable pageable);
    
    Page<DepartmentStaffResponse> findByIsActive(Boolean isActive, Pageable pageable);
}
