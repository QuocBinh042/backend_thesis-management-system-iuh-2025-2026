package vn.fit.iuh.thesis_service.repositories.registration;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeRegistrationPeriod;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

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
    @Query("{ 'type': ?0, 'major_id': ?1, 'cohort_id': ?2, 'start_date': { $lt: ?4 }, 'end_date': { $gt: ?3 } }")
    List<CommitteeRegistrationPeriod> findByTimeOverlap(
            CommitteeType type,
            String majorId,
            String cohortId,
            Instant startDate,
            Instant endDate
    );

    List<CommitteeRegistrationPeriod> findByMajorIdAndCohortId(String majorId, String cohortId);

    boolean existsByMajorIdAndCohortIdAndEndDateAfter(String majorId, String cohortId, Instant startDate);

    boolean existsByMajorIdAndCohortIdAndEndDateAfterAndIdNot(String majorId, String cohortId, Instant startDate, String id);

    boolean existsByTypeAndMajorIdAndCohortIdAndStartDateLessThanAndEndDateGreaterThan(
            CommitteeType type,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate
    );

    boolean existsByTypeAndMajorIdAndCohortIdAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
            CommitteeType type,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate,
            String id
    );

    boolean existsByTypeAndMasterTrackAndMajorIdAndCohortIdAndStartDateLessThanAndEndDateGreaterThan(
            CommitteeType type,
            MasterTrack masterTrack,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate
    );

    boolean existsByTypeAndMasterTrackAndMajorIdAndCohortIdAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
            CommitteeType type,
            MasterTrack masterTrack,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate,
            String id
    );

    // Methods with enabled = true filter for overlap checking
    boolean existsByTypeAndMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThan(
            CommitteeType type,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate
    );

    boolean existsByTypeAndMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
            CommitteeType type,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate,
            String id
    );

    boolean existsByTypeAndMasterTrackAndMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThan(
            CommitteeType type,
            MasterTrack masterTrack,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate
    );

    boolean existsByTypeAndMasterTrackAndMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
            CommitteeType type,
            MasterTrack masterTrack,
            String majorId,
            String cohortId,
            Instant endDate,
            Instant startDate,
            String id
    );

    Page<CommitteeRegistrationPeriod> findAllByMajorId(String majorId, Pageable pageable);

    Page<CommitteeRegistrationPeriod> findAllByTypeAndMajorId(
            CommitteeType type, String majorId, Pageable pageable);

    Page<CommitteeRegistrationPeriod> findAllByTypeAndMasterTrackAndMajorId(
            CommitteeType type, MasterTrack masterTrack, String majorId, Pageable pageable);

    Page<CommitteeRegistrationPeriod> findAllByTypeAndMajorIdAndCohortId(
            CommitteeType type, String majorId, String cohortId, Pageable pageable);

    Page<CommitteeRegistrationPeriod> findAllByTypeAndMasterTrackAndMajorIdAndCohortId(
            CommitteeType type, MasterTrack masterTrack, String majorId, String cohortId, Pageable pageable);

    Optional<CommitteeRegistrationPeriod> findFirstByTypeAndMajorIdAndCohortIdAndEnabledTrueAndEndDateAfterOrderByStartDateDescCreatedAtDesc(
            CommitteeType type,
            String majorId,
            String cohortId,
            Instant currentTime
    );

    Optional<CommitteeRegistrationPeriod> findFirstByTypeAndMasterTrackAndMajorIdAndCohortIdAndEnabledTrueAndEndDateAfterOrderByStartDateDescCreatedAtDesc(
            CommitteeType type,
            MasterTrack masterTrack,
            String majorId,
            String cohortId,
            Instant currentTime
    );

    @Query(value = "{ 'type': ?0, 'major_id': ?1, 'cohort_id': ?2, 'enabled': true, 'end_date': { $gt: ?3 }, 'track': null }", 
           sort = "{ 'start_date': -1, 'created_at': -1 }")
    Optional<CommitteeRegistrationPeriod> findFirstByTypeAndMajorIdAndCohortIdAndMasterTrackIsNullAndEnabledTrueAndEndDateAfter(
            CommitteeType type,
            String majorId,
            String cohortId,
            Instant currentTime
    );

    List<CommitteeRegistrationPeriod> findByCohortIdAndType(String cohortId, CommitteeType type);

}
