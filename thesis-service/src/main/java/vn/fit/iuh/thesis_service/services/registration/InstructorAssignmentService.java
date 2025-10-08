package vn.fit.iuh.thesis_service.services.registration;

import vn.fit.iuh.thesis_service.dtos.request.end.InstructorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.BulkDecideSupervisorAssignmentByIdsRequest;
import vn.fit.iuh.thesis_service.dtos.request.end.InstructorAssignmentUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;

import java.util.List;

/**
 * Service interface for managing instructor assignments.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentService.java
 * @date 6/11/2025 3:08 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface InstructorAssignmentService {
    // ==================== CRUD OPERATIONS ====================
    InstructorAssignmentResponse create(InstructorAssignmentCreateRequest request);

    InstructorAssignmentResponse update(String id, InstructorAssignmentUpdateRequest request);

    void delete(String id);

    InstructorAssignmentResponse findById(String id);

    PaginationResponse<InstructorAssignmentResponse> findAll(int page, int pageSize);

    // ==================== QUERY OPERATIONS ====================
    List<InstructorAssignmentInfoResponse> findByStudentId(String studentId);

    List<InstructorAssignmentInfoResponse> findBySupervisorId(String supervisorId);

    List<InstructorAssignmentResponse> findByStudentIdAndSupervisorId(String studentId, String supervisorId);

    PaginationResponse<InstructorAssignmentInfoResponse> findByRegistrationPeriod(String registrationPeriodId, int page, int size);

    // ==================== DECISION OPERATIONS ====================
    int bulkDecideByIds(BulkDecideSupervisorAssignmentByIdsRequest request);

    boolean decideAndUpdateStatus(String assignmentId, InstructorAssignmentUpdateRequest updateRequest);
}
