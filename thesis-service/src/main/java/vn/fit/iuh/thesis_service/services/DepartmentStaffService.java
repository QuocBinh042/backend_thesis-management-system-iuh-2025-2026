package vn.fit.iuh.thesis_service.services;

import vn.fit.iuh.thesis_service.dtos.request.DepartmentStaffRequest;
import vn.fit.iuh.thesis_service.dtos.response.DepartmentStaffResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;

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
    
    PaginationResponse<DepartmentStaffResponse> findAll(int page, int pageSize);
    
    PaginationResponse<DepartmentStaffResponse> findByDepartmentId(String departmentId, int page, int pageSize);
    
    PaginationResponse<DepartmentStaffResponse> findByIsActive(Boolean isActive, int page, int pageSize);
}
