package vn.fit.iuh.thesis_service.repositories.academic;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortRepository.java
 * @date 6/7/2025 12:51 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface CohortRepository extends MongoRepository<Cohort, String> {

    Page<Cohort> findByIntakeYear(Integer intakeYear, Pageable pageable);

    List<Cohort> findAllByStatusNot(CohortStatus status);

    List<Cohort> findCohortByName(String name);

    @Query("{'program_version_info.program_version_id': {$in: ?0}}")
    List<Cohort> findByProgramVersionIdIn(List<String> programVersionIds);

    @Query(value = "{'program_version_info.program_version_id': ?0}", exists = true)
    boolean existsByProgramVersionId(String programVersionId);
}
