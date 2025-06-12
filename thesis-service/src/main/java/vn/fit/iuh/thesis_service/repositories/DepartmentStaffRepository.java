package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import vn.fit.iuh.thesis_service.domain.DepartmentStaff;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentStaffRepository.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface DepartmentStaffRepository extends MongoRepository<DepartmentStaff, String> {
    DepartmentStaff findByUserId(String userId);
    
    Page<DepartmentStaff> findByDepartmentId(String departmentId, Pageable pageable);
    
    Page<DepartmentStaff> findByIsActive(Boolean isActive, Pageable pageable);
    
    @Query("{'departmentId': ?0, 'isActive': ?1}")
    Page<DepartmentStaff> findByDepartmentIdAndIsActive(String departmentId, Boolean isActive, Pageable pageable);
}
