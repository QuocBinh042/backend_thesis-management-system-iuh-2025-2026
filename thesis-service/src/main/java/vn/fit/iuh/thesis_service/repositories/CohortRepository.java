package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.domain.Cohort;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortRepository.java
 * @date 6/7/2025 12:51 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CohortRepository extends MongoRepository<Cohort, String> {

    Page<Cohort> findByIntakeYear(Integer intakeYear, Pageable pageable);

    Optional<Cohort> findByName(String name);

    List<Cohort> findAllByStatusNot(CohortStatus status);
}
