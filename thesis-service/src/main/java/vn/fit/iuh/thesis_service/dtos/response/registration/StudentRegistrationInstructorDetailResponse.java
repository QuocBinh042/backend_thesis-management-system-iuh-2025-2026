package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.time.LocalDate;
import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationDetailResponse.java
 * @date 8/6/2025 12:32 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistrationInstructorDetailResponse {
    private String id;
    private String registrationId;
    private StudentInfoResponse student;
    private List<InstructorDetailAssignmentResponse> instructorDetailAssignments;
    private TopicResponse topic;
    private String thesisWorkDirection;
    private LocalDate assignedDate;
    private LocalDate endedDate;
    private AssignmentStatus status;
}