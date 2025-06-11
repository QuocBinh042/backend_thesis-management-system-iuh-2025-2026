package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import vn.fit.iuh.thesis_service.domain.InstituteStaff;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstituteStaffRepository.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface InstituteStaffRepository extends MongoRepository<InstituteStaff, String> {
    InstituteStaff findByUserId(String userId);
    
    @Query("{'instituteName': {$regex: ?0, $options: 'i'}}")
    Page<InstituteStaff> findByInstituteNameContainingIgnoreCase(String instituteName, Pageable pageable);

    Page<InstituteStaff> findByInstituteName(String instituteName, Pageable pageable);
}
