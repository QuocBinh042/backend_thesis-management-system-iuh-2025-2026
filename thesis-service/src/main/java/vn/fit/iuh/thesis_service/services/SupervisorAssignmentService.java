package vn.fit.iuh.thesis_service.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentService.java
 * @date 6/11/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface SupervisorAssignmentService {
    SupervisorAssignmentResponse create(SupervisorAssignmentRequest request);
    
    SupervisorAssignmentResponse update(String id, SupervisorAssignmentRequest request);
    
    void delete(String id);
    
    SupervisorAssignmentResponse findById(String id);
    
    Page<SupervisorAssignmentResponse> findAll(Pageable pageable);
    
    Page<SupervisorAssignmentResponse> findByStudentId(String studentId, Pageable pageable);
    
    Page<SupervisorAssignmentResponse> findBySupervisorId(String supervisorId, Pageable pageable);

    Page<SupervisorAssignmentResponse> findByStudentIdAndSupervisorId(String studentId, String supervisorId, Pageable pageable);

    Page<SupervisorAssignmentResponse> findByMilestoneStageKey(StageKey stageKey, Pageable pageable);
}
