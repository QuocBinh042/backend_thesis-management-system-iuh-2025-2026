package vn.fit.iuh.thesis_service.repositories.committee;


import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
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
@Repository
public interface CommitteeRepository extends MongoRepository<Committee, String> {

    List<Committee> findByPeriodId(String periodId);

    List<Committee> findByPeriodIdIn(List<String> periodIds);
    
    List<Committee> findByPeriodIdAndStatus(String periodId, CommitteeStatus status);
    
    @Query(value = "{ '_id': ?0 }", fields = "{ 'studentIds': 1 }")
    Committee findByIdWithStudentIds(String id);
    
    @Query(value = "{ 'members': ?0 }", fields = "{ '_id': 1, 'name': 1 }")
    List<Committee> findByMembersContaining(String memberId);
}