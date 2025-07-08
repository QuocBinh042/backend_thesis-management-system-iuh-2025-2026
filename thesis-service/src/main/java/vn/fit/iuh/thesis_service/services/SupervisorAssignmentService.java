package vn.fit.iuh.thesis_service.services;

import vn.fit.iuh.thesis_service.dtos.request.BulkDecideSupervisorAssignmentByIdsRequest;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;

import java.util.List;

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
    SupervisorAssignmentResponse create(SupervisorAssignmentCreateRequest request);

    SupervisorAssignmentResponse update(String id, SupervisorAssignmentUpdateRequest request);

    void delete(String id);

    SupervisorAssignmentResponse findById(String id);

    PaginationResponse<SupervisorAssignmentResponse> findAll(int page, int pageSize);

    List<SupervisorAssignmentInfoResponse> findByStudentId(String studentId);

    List<SupervisorAssignmentInfoResponse> findBySupervisorId(String supervisorId);

    List<SupervisorAssignmentResponse> findByStudentIdAndSupervisorId(String studentId, String supervisorId);

    PaginationResponse<SupervisorAssignmentInfoResponse> findByRegistrationPeriod(String registrationPeriodId, int page, int size);

    int bulkDecideByIds(BulkDecideSupervisorAssignmentByIdsRequest request);


    boolean decideAndUpdateStatus(String assignmentId, vn.fit.iuh.thesis_service.dtos.request.SupervisorAssignmentUpdateRequest updateRequest);


}
