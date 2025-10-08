package vn.fit.iuh.thesis_service.repositories.registration;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeRegistrationPeriod;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRegistrationPeriodRepository.java
 * @date 9/7/2025 5:27 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CommitteeRegistrationPeriodRepository extends MongoRepository<CommitteeRegistrationPeriod, String> {
    @Query("{ 'type': ?0, 'degree_level': ?1, 'major_id': ?2, 'cohort_id': ?3, 'start_date': { $lt: ?5 }, 'end_date': { $gt: ?4 } }")
    List<CommitteeRegistrationPeriod> findByTimeOverlap(
            CommitteeType type,
            DegreeLevel degreeLevel,
            String majorId,
            String cohortId,
            Instant startDate,
            Instant endDate
    );

    List<CommitteeRegistrationPeriod> findByMajorIdAndCohortId(String majorId, String cohortId);

    boolean existsByMajorIdAndCohortIdAndEndDateAfter(String majorId, String cohortId, Instant startDate);

    boolean existsByMajorIdAndCohortIdAndEndDateAfterAndIdNot(String majorId, String cohortId, Instant startDate, String id);

    boolean existsByTypeAndDegreeLevelAndMajorIdAndCohortIdAndStartDateLessThanAndEndDateGreaterThan(
            CommitteeType type,
            DegreeLevel degreeLevel,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate
    );

    boolean existsByTypeAndDegreeLevelAndMajorIdAndCohortIdAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
            CommitteeType type,
            DegreeLevel degreeLevel,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate,
            String id
    );
    Page<CommitteeRegistrationPeriod> findAllByMajorId(String majorId, Pageable pageable);

    Page<CommitteeRegistrationPeriod> findAllByDegreeLevelAndTypeAndMajorId(
            DegreeLevel degreeLevel, CommitteeType type, String majorId, Pageable pageable);

    Page<CommitteeRegistrationPeriod> findAllByDegreeLevelAndTypeAndMasterTrackAndMajorId(
            DegreeLevel degreeLevel, CommitteeType type, MasterTrack masterTrack, String majorId, Pageable pageable);

}
