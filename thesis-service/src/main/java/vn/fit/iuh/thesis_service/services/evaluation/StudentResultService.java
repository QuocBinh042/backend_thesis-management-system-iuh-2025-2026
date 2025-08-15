package vn.fit.iuh.thesis_service.services.evaluation;

import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentResultCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.StudentResultUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.StudentResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;

import java.util.List;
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

    StudentResultResponse create(StudentResultCreateRequest request);

    StudentResultResponse update(String id, StudentResultUpdateRequest request);

    void delete(String id);

    StudentResultResponse findById(String id);

    StudentResultResponse findByStudentId(String studentId);

    PaginationResponse<StudentResultResponse> findAll(int page, int pageSize);

    List<StudentResultResponse> findByFinalResult(String finalResult);

    List<StudentResultResponse> findByScoreRange(Double minScore, Double maxScore);
}