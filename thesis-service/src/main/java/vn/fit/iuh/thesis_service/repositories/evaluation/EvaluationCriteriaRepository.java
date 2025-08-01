package vn.fit.iuh.thesis_service.repositories.evaluation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.evaluation.EvaluationCriteria;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluationCriteriaRepository.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface EvaluationCriteriaRepository extends MongoRepository<EvaluationCriteria, String> {

    List<EvaluationCriteria> findByFacultyIdAndDegreeLevelAndCommitteeType(String facultyId, DegreeLevel degreeLevel, CommitteeType committeeType);

    Page<EvaluationCriteria> findByActiveTrue(Pageable pageable);

    List<EvaluationCriteria> findByDefaultCriteriaTrue();

    List<EvaluationCriteria> findByFacultyIdAndTrack(String facultyId, MasterTrack track);

    List<EvaluationCriteria> findByFacultyId(String facultyId);
}