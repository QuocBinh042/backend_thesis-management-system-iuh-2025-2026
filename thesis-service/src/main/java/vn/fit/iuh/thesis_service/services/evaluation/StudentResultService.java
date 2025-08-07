package vn.fit.iuh.thesis_service.services.evaluation;

import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentResultRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.StudentResultResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentResultService.java
 * @date 8/1/2025 9:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface StudentResultService {

    StudentResultResponse create(StudentResultRequest request);

    StudentResultResponse update(String id, StudentResultRequest request);

    void delete(String id);

    StudentResultResponse findById(String id);

    PaginationResponse<StudentResultResponse> findAll(int page, int pageSize);
}
