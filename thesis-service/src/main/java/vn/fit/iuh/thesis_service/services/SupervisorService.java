package vn.fit.iuh.thesis_service.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorService.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface SupervisorService {
    SupervisorResponse create(SupervisorRequest request);
    
    SupervisorResponse update(String id, SupervisorRequest request);
    
    void delete(String id);
    
    SupervisorResponse findById(String id);
    
    SupervisorResponse findByUserId(String userId);
    
    Page<SupervisorResponse> findAll(Pageable pageable);
    
    Page<SupervisorResponse> findByDepartmentId(String departmentId, Pageable pageable);
    
    Page<SupervisorResponse> findByMajorId(String majorId, Pageable pageable);
    
    Page<SupervisorResponse> findByIsInternal(Boolean isInternal, Pageable pageable);
    
    Page<SupervisorResponse> findByIsApproved(Boolean isApproved, Pageable pageable);
}
