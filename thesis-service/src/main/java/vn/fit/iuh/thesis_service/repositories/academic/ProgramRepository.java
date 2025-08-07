package vn.fit.iuh.thesis_service.repositories.academic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.domain.academic.Program;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramRepository.java
 * @date 6/4/2025 12:44 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Repository
public interface ProgramRepository extends MongoRepository<Program, String> {
    Page<Program> findByDegreeLevel(DegreeLevel degreeLevel, Pageable pageable);

    List<Program> findByVersionIdsContaining(String versionId);

    Optional<Program> findByDegreeLevelAndTrack(DegreeLevel degreeLevel, MasterTrack track);

    List<Program> findAllByIdIn(List<String> ids);
}
