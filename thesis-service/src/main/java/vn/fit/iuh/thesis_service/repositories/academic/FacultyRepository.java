package vn.fit.iuh.thesis_service.repositories.academic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.academic.Faculty;

import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyRepository.java
 * @date 6/12/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface FacultyRepository extends MongoRepository<Faculty, String> {
    boolean existsByCode(String code);
    boolean existsByName(String name);

    Page<Faculty> findByIsActive(Boolean isActive, Pageable pageable);

    @Query("{'$or': [{'code': {$regex: ?0, $options: 'i'}}, {'name': {$regex: ?0, $options: 'i'}}]}")
    Page<Faculty> search(String keyword, Pageable pageable);
    Optional<Faculty> findByNameIgnoreCase(String name);

    @Query("{'isActive': ?0, '$or': [{'code': {$regex: ?1, $options: 'i'}}, {'name': {$regex: ?2, $options: 'i'}}]}")
    Page<Faculty> findByIsActiveAndCodeContainingIgnoreCaseOrNameContainingIgnoreCase(
        Boolean isActive, String code, String name, Pageable pageable);
}