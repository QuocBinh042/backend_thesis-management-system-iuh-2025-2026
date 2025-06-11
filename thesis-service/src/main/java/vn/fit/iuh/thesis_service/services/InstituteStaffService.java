package vn.fit.iuh.thesis_service.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fit.iuh.thesis_service.dtos.request.InstituteStaffRequest;
import vn.fit.iuh.thesis_service.dtos.response.InstituteStaffResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstituteStaffService.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface InstituteStaffService {
    InstituteStaffResponse create(InstituteStaffRequest request);
    
    InstituteStaffResponse update(String id, InstituteStaffRequest request);
    
    void delete(String id);
    
    InstituteStaffResponse findById(String id);
    
    InstituteStaffResponse findByUserId(String userId);
    
    Page<InstituteStaffResponse> findAll(Pageable pageable);
    
    Page<InstituteStaffResponse> findByInstituteName(String instituteName, Pageable pageable);
}
