package vn.fit.iuh.thesis_service.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import vn.fit.iuh.thesis_service.domain.SupervisorAssignment;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentRepository.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface SupervisorAssignmentRepository extends MongoRepository<SupervisorAssignment, String> {
    Page<SupervisorAssignment> findByStudentId(String studentId, Pageable pageable);
    
    Page<SupervisorAssignment> findBySupervisorId(String supervisorId, Pageable pageable);
    
    Page<SupervisorAssignment> findByMilestoneStageKey(StageKey stageKey, Pageable pageable);
    
    @Query("{'studentId': ?0, 'supervisorId': ?1}")
    Page<SupervisorAssignment> findByStudentIdAndSupervisorId(String studentId, String supervisorId, Pageable pageable);

    @Query("{'studentId': ?0, 'milestone.stageKey': ?1}")
    SupervisorAssignment findByStudentIdAndMilestoneStageKey(String studentId, StageKey stageKey);
}
