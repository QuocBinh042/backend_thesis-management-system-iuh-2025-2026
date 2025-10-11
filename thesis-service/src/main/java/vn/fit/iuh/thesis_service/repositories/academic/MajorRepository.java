package vn.fit.iuh.thesis_service.repositories.academic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.academic.Major;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorRepository.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface MajorRepository extends MongoRepository<Major, String> {
    Major findByCode(String code);

    Page<Major> findByFacultyId(String facultyId, Pageable pageable);

    Page<Major> findByIsActive(Boolean isActive, Pageable pageable);

    @Query("{ $or: [ {'code': { $regex: ?0, $options: 'i' }}, {'name': { $regex: ?0, $options: 'i' }} ] }")
    Page<Major> search(String keyword, Pageable pageable);

    @Query("{'facultyId': ?0, 'isActive': ?1}")
    List<Major> findByFacultyIdAndActive(String facultyId, Boolean isActive);

    List<Major> findAllByFacultyId(String facultyId);

    boolean existsByCodeAndFacultyId(String code, String facultyId);

    List<Major> findAllByCode(String code);

    @Query("{$or: [ {'code': { $regex: ?0, $options: 'i' }}, {'name': { $regex: ?0, $options: 'i' }} ] }")
    List<Major> findByCodeIgnoreCaseOrNameIgnoreCase(String keyword);

    List<Major> findByFacultyId(String facultyId);

    List<Major> findByIsActive(Boolean isActive);
}
