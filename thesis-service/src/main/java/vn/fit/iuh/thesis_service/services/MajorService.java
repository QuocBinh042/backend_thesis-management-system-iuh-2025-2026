package vn.fit.iuh.thesis_service.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fit.iuh.thesis_service.dtos.request.MajorRequest;
import vn.fit.iuh.thesis_service.dtos.response.MajorResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorService.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface MajorService {
    MajorResponse create(MajorRequest request);
    
    MajorResponse update(String id, MajorRequest request);
    
    void delete(String id);
    
    MajorResponse findById(String id);
    
    MajorResponse findByCode(String code);
    
    Page<MajorResponse> findAll(Pageable pageable);
    
    Page<MajorResponse> findByDepartmentId(String departmentId, Pageable pageable);
    
    Page<MajorResponse> findByIsActive(Boolean isActive, Pageable pageable);
    
    Page<MajorResponse> search(String keyword, Pageable pageable);
}
