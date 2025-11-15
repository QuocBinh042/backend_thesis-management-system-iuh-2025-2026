package vn.fit.iuh.thesis_service.services.registration;

import vn.fit.iuh.thesis_service.dtos.request.registration.StudentRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentTimelineOverviewResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentWithAssignmentsResponse;

import java.time.LocalDate;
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

    StudentRegistrationResponse create(StudentRegistrationCreateRequest request);

    StudentRegistrationResponse update(String id, StudentRegistrationCreateRequest request);

    void delete(String id);

    StudentRegistrationResponse findById(String id);

    PaginationResponse<StudentRegistrationResponse> findAll(int page, int pageSize);

    List<StudentRegistrationResponse> findByStudentId(String studentId);

    Optional<StudentRegistrationInstructorDetailResponse> getStudentDetail(String studentId);
    
    Optional<StudentRegistrationInstructorDetailResponse> getStudentDetailWithFullHistory(String studentId);

    Optional<StudentTimelineOverviewResponse> getStudentTimelineOverview(String studentId);

    PaginationResponse<StudentRegistrationInstructorDetailResponse> getStudentRegistrationByPeriod(
            String periodId,
            int page,
            int pageSize);

    PaginationResponse<StudentWithAssignmentsResponse> getStudentsWithAssignmentsByCohortAndMajor(
            String cohortId,
            String majorId,
            int page,
            int pageSize);

    PaginationResponse<StudentWithAssignmentsResponse> getStudentsWithAssignmentsByCohortAndMajorWithKeyword(
            String cohortId,
            String majorId,
            String keyword,
            int page,
            int pageSize);

    void addInstructorAssignmentToStudent(String studentId, String assignmentId, String registrationPeriodId);
    
    void addInstructorAssignmentToStudent(String studentId, String assignmentId, String registrationPeriodId, String thesisWorkDirection);
    
    void updateThesisWorkDirection(String studentId, String thesisWorkDirection);
    
    void markStudentsAsOfficial(List<String> studentIds, LocalDate assignedDate);
    
    void markStudentsAsEnded(List<String> studentIds, LocalDate endedDate);
    
    void assignTopicToStudent(String studentId, String topicId);
    
}