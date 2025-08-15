package vn.fit.iuh.thesis_service.services.registration;

import vn.fit.iuh.thesis_service.dtos.request.registration.StudentRegistrationRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationByPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationOverviewResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationSimpleResponse;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationService.java
 * @date 8/4/2025 10:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface StudentRegistrationService {

    StudentRegistrationResponse create(StudentRegistrationRequest request);

    StudentRegistrationResponse update(String id, StudentRegistrationRequest request);

    void delete(String id);

    StudentRegistrationResponse findById(String id);

    PaginationResponse<StudentRegistrationResponse> findAll(int page, int pageSize);

    List<StudentRegistrationResponse> findByStudentId(String studentId);

    Optional<StudentRegistrationOverviewResponse> getOverviewByStudentId(String studentId);

    PaginationResponse<StudentRegistrationResponse> findByTopicId(String topicId, int page, int pageSize);

    PaginationResponse<StudentRegistrationByPeriodResponse> getStudentRegistrationByPeriod(String periodId, int page, int pageSize);

    PaginationResponse<StudentRegistrationByPeriodResponse> getStudentRegistrationByPeriodWithFilters(
            String periodId,
            String studentRole,
            String facultyId,
            int page,
            int pageSize);

    PaginationResponse<StudentRegistrationSimpleResponse> getStudentRegistrationSimpleByPeriodWithFilters(
            String periodId,
            String studentRole,
            String facultyId,
            int page,
            int pageSize);
}