package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.Department;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DepartmentRepository.java
 * @date 6/8/2025 4:47 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface DepartmentRepository extends MongoRepository<Department, String> {
    boolean existsByName(String name);
    
    Page<Department> findByIsActive(Boolean isActive, Pageable pageable);
    
    @Query("{'$or': [{'code': {$regex: ?0, $options: 'i'}}, {'name': {$regex: ?0, $options: 'i'}}]}")
    Page<Department> search(String keyword, Pageable pageable);
}
