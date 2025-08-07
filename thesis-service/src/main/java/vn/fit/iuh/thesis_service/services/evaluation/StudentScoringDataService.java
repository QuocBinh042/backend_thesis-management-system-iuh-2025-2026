package vn.fit.iuh.thesis_service.services.evaluation;

import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentScoringDataRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.StudentScoringDataResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentScoringDataService.java
 * @date 8/1/2025 9:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface StudentScoringDataService {

    StudentScoringDataResponse create(StudentScoringDataRequest request);

    StudentScoringDataResponse update(String id, StudentScoringDataRequest request);

    void delete(String id);

    StudentScoringDataResponse findById(String id);

    PaginationResponse<StudentScoringDataResponse> findAll(int page, int pageSize);
}
