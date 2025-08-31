package vn.fit.iuh.thesis_service.repositories.evaluation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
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
@Repository
public interface EvaluationCriteriaRepository extends MongoRepository<EvaluationCriteria, String> {

    Page<EvaluationCriteria> findAll(Pageable pageable);
    
    List<EvaluationCriteria> findByDegreeLevel(DegreeLevel degreeLevel);
    
    List<EvaluationCriteria> findByTrack(MasterTrack track);
    
    List<EvaluationCriteria> findByDegreeLevelAndTrack(DegreeLevel degreeLevel, MasterTrack track);
    
    List<EvaluationCriteria> findByActive(Boolean active);
    
    List<EvaluationCriteria> findByType(String type);
    
    List<EvaluationCriteria> findByMajorId(String majorId);
}