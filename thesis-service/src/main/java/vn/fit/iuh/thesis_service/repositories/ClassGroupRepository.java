package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import vn.fit.iuh.thesis_service.domain.ClassGroup;
import vn.fit.iuh.thesis_service.dtos.response.ClassGroupFindByMajorIdResponse;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupRepository.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface ClassGroupRepository extends MongoRepository<ClassGroup, String> {
    ClassGroup findByCode(String code);

    Page<ClassGroup> findByCohortId(String cohortId, Pageable pageable);

    Page<ClassGroup> findByMajorId(String majorId, Pageable pageable);

    Page<ClassGroup> findByIsActive(Boolean isActive, Pageable pageable);

    @Query("{'cohortId': ?0, 'majorId': ?1, 'isActive': ?2}")
    Page<ClassGroup> findByCohortIdAndMajorIdAndIsActive(String cohortId, String majorId, Boolean isActive, Pageable pageable);

    @Query("{'$or': [{'code': {$regex: ?0, $options: 'i'}}, {'name': {$regex: ?0, $options: 'i'}}]}")
    Page<ClassGroup> search(String keyword, Pageable pageable);


    @Query("{'majorId': ?0, 'isActive': ?1}")
    List<ClassGroup> findAllByMajorIdAndIsActive(String majorId, Boolean isActive);

    List<ClassGroup> findAllByMajorId(String majorId);

    List<ClassGroup> findAllByCohortId(String cohortId);

    List<ClassGroup> findAllByCohortIdAndMajorId(String cohortId, String majorId);
}
