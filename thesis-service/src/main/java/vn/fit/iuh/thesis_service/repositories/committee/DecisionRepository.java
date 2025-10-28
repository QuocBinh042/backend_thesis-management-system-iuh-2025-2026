package vn.fit.iuh.thesis_service.repositories.committee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;
import vn.fit.iuh.thesis_service.domain.committee.Decision;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DecisionRepository.java
 * @date 8/1/2025 7:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Repository
public interface DecisionRepository extends MongoRepository<Decision, String> {
    List<Decision> findByPeriodId(String periodId);
    
    Page<Decision> findByPeriodId(String periodId, Pageable pageable);
    
    List<Decision> findByPeriodIdAndDecisionType(String periodId, DecisionType decisionType);
}
