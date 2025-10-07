package vn.fit.iuh.thesis_service.repositories.committee;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.domain.committee.Committee;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRepository.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CommitteeRepository extends MongoRepository<Committee, String> {

    Page<Committee> findByStatus(CommitteeStatus status, Pageable pageable);

    List<Committee> findByTypeAndFacultyId(CommitteeType type, String facultyId);

    List<Committee> findByStudentIdsContaining(String studentId);

    Page<Committee> findByPeriodAndType(String period, CommitteeType type, Pageable pageable);

    List<Committee> findByFacultyId(String facultyId);

    Page<Committee> findByPeriod(String period, Pageable pageable);

    List<Committee> findByFacultyIdAndPeriodAndDegreeLevelAndType(String facultyId, String period, DegreeLevel degreeLevel, CommitteeType type);
}