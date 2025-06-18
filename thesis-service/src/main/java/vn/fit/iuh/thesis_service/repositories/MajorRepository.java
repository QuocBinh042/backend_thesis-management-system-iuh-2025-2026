package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import vn.fit.iuh.thesis_service.domain.Major;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorRepository.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface MajorRepository extends MongoRepository<Major, String> {
    Major findByCode(String code);

    Page<Major> findByFacultyId(String facultyId, Pageable pageable);

    Page<Major> findByIsActive(Boolean isActive, Pageable pageable);

    @Query("{ 'facultyId': ?0, 'isActive': ?1 }")
    Page<Major> findByFacultyIdAndIsActive(String facultyId, Boolean isActive, Pageable pageable);

    @Query("{ $or: [ {'code': { $regex: ?0, $options: 'i' }}, {'name': { $regex: ?0, $options: 'i' }} ] }")
    Page<Major> search(String keyword, Pageable pageable);

    Page<Major> findByIsActiveAndCodeContainingIgnoreCaseOrNameContainingIgnoreCase(
            Boolean isActive,
            String codeKeyword,
            String nameKeyword,
            Pageable pageable
    );

    @Query("{ $and: ["
            + "{ $or: [ {'code': { $regex: ?1, $options: 'i' }}, {'name': { $regex: ?1, $options: 'i' }} ] },"
            + "{ $or: [ {'facultyId': ?2}, {'facultyCode': ?3} ] },"
            + "{ $or: [ { 'isActive': ?0 }, { 'isActive': { $exists: true } } ] }"
            + "] }")
    Page<Major> findByIsActiveAndKeywordAndFaculty(
            Boolean isActive,
            String keyword,
            String facultyId,
            String facultyCode,
            Pageable pageable
    );
}

