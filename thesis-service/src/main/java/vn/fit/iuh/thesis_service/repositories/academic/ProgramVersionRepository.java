package vn.fit.iuh.thesis_service.repositories.academic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramConfigVersionRepository.java
 * @date 6/4/2025 10:49 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface ProgramVersionRepository extends MongoRepository<ProgramVersion, String> {

        Page<ProgramVersion> findByActive(boolean isActive, Pageable pageable);

        boolean existsByName(String name);

        List<ProgramVersion> findProgramVersionByDegreeLevel(DegreeLevel degreeLevel);

        List<ProgramVersion> findProgramVersionByDegreeLevelAndActive(DegreeLevel degreeLevel, boolean active);

        Page<ProgramVersion> findByDegreeLevelAndActive(DegreeLevel degreeLevel, boolean active, Pageable pageable);

        Page<ProgramVersion> findByDegreeLevel(DegreeLevel degreeLevel, Pageable pageable);

        Optional<ProgramVersion> findFirstByActiveTrueAndDegreeLevelAndTrackOrderByCreatedAtDesc(
                        DegreeLevel degreeLevel, MasterTrack track);

        Optional<ProgramVersion> findFirstByActiveTrueAndDegreeLevelAndTrackIsNullOrderByCreatedAtDesc(
                        DegreeLevel degreeLevel);

        @Query("{'degree_level': ?0}")
        List<ProgramVersion> findByDegreeLevel(DegreeLevel degreeLevel);

        @Query("{'degree_level': ?0, $or: [{'name': {$regex: ?1, $options: 'i'}}, {'regulation_document': {$regex: ?1, $options: 'i'}}]}")
        Page<ProgramVersion> findByDegreeLevelAndKeywordContainingIgnoreCase(
                        DegreeLevel degreeLevel, String keyword, Pageable pageable);
}
