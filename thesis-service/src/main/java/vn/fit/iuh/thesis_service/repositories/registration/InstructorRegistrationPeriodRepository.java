package vn.fit.iuh.thesis_service.repositories.registration;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.registration.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.time.Instant;
import java.util.List;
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
public interface InstructorRegistrationPeriodRepository extends MongoRepository<InstructorRegistrationPeriod, String> {
    Optional<InstructorRegistrationPeriod> findFirstByEnabledTrueAndEndDateAfterOrderByStartDateDescCreatedAtDesc(Instant now);

    InstructorRegistrationPeriod findTopByEnabledTrueAndEndDateAfterOrderByStartDateDescCreatedAtDesc(Instant now);

    @Query("{ 'startDate': { $lt: ?1 }, 'endDate': { $gt: ?0 }}")
    List<InstructorRegistrationPeriod> findByTimeOverlap(Instant startDate, Instant endDate);
    
    // Filter by major and cohort
    @Query("{ 'majorId': ?0, 'cohortId': ?1 }")
    Page<InstructorRegistrationPeriod> findByMajorIdAndCohortId(String majorId, String cohortId, Pageable pageable);

    @Query("{ 'majorId': ?0, 'cohortId': ?1 }")
    List<InstructorRegistrationPeriod> findByMajorIdAndCohortId(String majorId, String cohortId);

    Optional<InstructorRegistrationPeriod> findFirstByMajorIdAndCohortIdAndEnabledTrueAndEndDateAfterOrderByStartDateDescCreatedAtDesc(
            String majorId,
            String cohortId,
            Instant now);

    boolean existsByMajorIdAndCohortIdAndMasterTrackAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThan(
            String majorId,
            String cohortId,
            MasterTrack masterTrack,
            Instant endDate,
            Instant startDate
    );

    boolean existsByMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThan(
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate
    );

    boolean existsByMajorIdAndCohortIdAndMasterTrackAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
            String majorId,
            String cohortId,
            MasterTrack masterTrack,
            Instant endDate,
            Instant startDate,
            String id
    );

    boolean existsByMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate,
            String id
    );
} 