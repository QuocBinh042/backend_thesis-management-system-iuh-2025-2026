package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.Student;
import vn.fit.iuh.thesis_service.constants.enums.DocumentStatus;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRepository.java
 * @date 6/8/2025 4:47 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface StudentRepository extends MongoRepository<Student, String> {
    Page<Student> findByDepartmentId(String departmentId, Pageable pageable);
    Page<Student> findByCohortId(String cohortId, Pageable pageable);
    
    Page<Student> findByStatus(DocumentStatus status, Pageable pageable);
    
    @Query("{'$or': [{'fullName': {$regex: ?0, $options: 'i'}}, {'email': {$regex: ?0, $options: 'i'}}]}")
    Page<Student> search(String keyword, Pageable pageable);
    
    @Query("{'departmentId': ?0, 'status': ?1}")
    Page<Student> findByDepartmentIdAndStatus(String departmentId, DocumentStatus status, Pageable pageable);
    
    @Query("{'cohortId': ?0, 'status': ?1}")
    Page<Student> findByCohortIdAndStatus(String cohortId, DocumentStatus status, Pageable pageable);
}
