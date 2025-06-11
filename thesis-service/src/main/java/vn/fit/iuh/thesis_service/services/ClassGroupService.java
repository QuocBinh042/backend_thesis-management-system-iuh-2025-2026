package vn.fit.iuh.thesis_service.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fit.iuh.thesis_service.dtos.request.ClassGroupRequest;
import vn.fit.iuh.thesis_service.dtos.response.ClassGroupResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupService.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface ClassGroupService {
    ClassGroupResponse create(ClassGroupRequest request);
    
    ClassGroupResponse update(String id, ClassGroupRequest request);
    
    void delete(String id);
    
    ClassGroupResponse findById(String id);
    
    ClassGroupResponse findByCode(String code);
    
    Page<ClassGroupResponse> findAll(Pageable pageable);
    
    Page<ClassGroupResponse> findByCohortId(String cohortId, Pageable pageable);
    
    Page<ClassGroupResponse> findByMajorId(String majorId, Pageable pageable);
    
    Page<ClassGroupResponse> findByIsActive(Boolean isActive, Pageable pageable);
    
    Page<ClassGroupResponse> search(String keyword, Pageable pageable);
}
