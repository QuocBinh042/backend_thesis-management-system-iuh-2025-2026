package vn.fit.iuh.thesis_service.services;

import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

/**
 * Service interface for managing supervisor assignments.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentService.java
 * @date 6/11/2025 3:08 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface SupervisorAssignmentService {
    SupervisorAssignmentResponse create(SupervisorAssignmentRequest request);

    SupervisorAssignmentResponse update(String id, SupervisorAssignmentRequest request);

    void delete(String id);

    SupervisorAssignmentResponse findById(String id);

    PaginationResponse<SupervisorAssignmentResponse> findAll(int page, int pageSize);

    PaginationResponse<SupervisorAssignmentResponse> findByStudentId(String studentId, int page, int pageSize);

    PaginationResponse<SupervisorAssignmentResponse> findBySupervisorId(String supervisorId, int page, int pageSize);

    PaginationResponse<SupervisorAssignmentResponse> findByMilestoneStageKey(StageKey stageKey, int page, int pageSize);

    PaginationResponse<SupervisorAssignmentResponse> findByStudentIdAndSupervisorId(String studentId, String supervisorId, int page, int pageSize);
}
