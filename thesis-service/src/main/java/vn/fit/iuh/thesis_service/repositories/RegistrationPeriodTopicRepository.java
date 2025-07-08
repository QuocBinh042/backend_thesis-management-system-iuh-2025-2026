package vn.fit.iuh.thesis_service.repositories;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.RegistrationPeriodTopic;
import vn.fit.iuh.thesis_service.dtos.response.RegistrationPeriodTopicsResponse;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RegistrationPeriodTopicRepository.java
 * @date 7/6/2025 12:42 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Repository
public interface RegistrationPeriodTopicRepository extends MongoRepository<RegistrationPeriodTopic, String> {
    List<RegistrationPeriodTopic> findAllByActive(boolean active);

    Page<RegistrationPeriodTopic> findAllByFacultyId(String facultyId, Pageable pageable);

    @Query("{ 'facultyId': ?2, 'startTime': { $lt: ?1 }, 'endTime': { $gt: ?0 }}")
    List<RegistrationPeriodTopic> findByTimeOverlap(Instant startTime, Instant endTime, String facultyId);

    RegistrationPeriodTopic findFirstByFacultyIdAndActiveOrderByEndTimeDesc(String facultyId, boolean active);

}
