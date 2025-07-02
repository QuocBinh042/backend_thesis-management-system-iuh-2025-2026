package vn.fit.iuh.thesis_service.repositories;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.Faculty;
import vn.fit.iuh.thesis_service.domain.InstructorRegistrationPeriod;

import java.time.Instant;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodRepository.java
 * @date 6/27/2025 5:17 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Repository
public interface InstructorRegistrationPeriodRepository extends MongoRepository<InstructorRegistrationPeriod, String>, PagingAndSortingRepository<InstructorRegistrationPeriod, String> {
    Page<InstructorRegistrationPeriod> findAllByFacultyId(String facultyId, Pageable pageable);
    Optional<InstructorRegistrationPeriod> findFirstByEnabledTrueAndEndDateAfterAndFacultyIdOrderByStartDateDescCreatedAtDesc(Instant now, String facultyId);

}


