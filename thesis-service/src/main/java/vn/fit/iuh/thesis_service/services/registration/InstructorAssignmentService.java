package vn.fit.iuh.thesis_service.services.registration;

import vn.fit.iuh.thesis_service.dtos.request.registration.BulkInstructorAssignmentRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAssignmentCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.BulkDecideInstructorAssignmentByIdsRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAssignmentUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.BulkAssignmentResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;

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
    InstructorAssignmentResponse create(InstructorAssignmentCreateRequest request);

    InstructorAssignmentResponse update(String id, InstructorAssignmentUpdateRequest request);

    void delete(String id);

    InstructorAssignmentResponse findById(String id);

    PaginationResponse<InstructorAssignmentResponse> findAll(int page, int pageSize);

    List<InstructorAssignmentInfoResponse> findByStudentId(String studentId);

    List<InstructorAssignmentInfoResponse> findByInstructorId(String instructorId);

    List<InstructorAssignmentResponse> findByStudentIdAndInstructorId(String studentId, String instructorId);

    int bulkDecideByIds(BulkDecideInstructorAssignmentByIdsRequest request);

    boolean decideAndUpdateStatus(String assignmentId, InstructorAssignmentUpdateRequest updateRequest);

    BulkAssignmentResultResponse bulkCreateAndApprove(BulkInstructorAssignmentRequest request);
    
    /**
     * Mark instructor assignments as OFFICIAL for students and update status
     * Used when PROPOSAL_APPROVAL decision is created
     */
    void markAssignmentsAsOfficial(List<String> studentIds, String actorId);
    
    /**
     * End instructor assignments for students and decrement instructor counts
     * Used when DEFENSE decision is created
     */
    void endAssignmentsAndDecrementCounts(List<String> studentIds, String actorId);
}
