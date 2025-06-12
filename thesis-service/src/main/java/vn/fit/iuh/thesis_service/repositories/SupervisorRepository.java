package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import vn.fit.iuh.thesis_service.domain.Supervisor;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRepository.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface SupervisorRepository extends MongoRepository<Supervisor, String> {
    Supervisor findByUserId(String userId);
    
    @Query("{'departmentId': ?0}")
    Page<Supervisor> findByDepartmentId(String departmentId, Pageable pageable);
    
    @Query("{'majorId': ?0}")
    Page<Supervisor> findByMajorId(String majorId, Pageable pageable);
    
    Page<Supervisor> findByIsInternal(Boolean isInternal, Pageable pageable);
    
    Page<Supervisor> findByIsApproved(Boolean isApproved, Pageable pageable);
    
    @Query("{'isInternal': ?0, 'isApproved': ?1}")
    Page<Supervisor> findByIsInternalAndIsApproved(Boolean isInternal, Boolean isApproved, Pageable pageable);
}
