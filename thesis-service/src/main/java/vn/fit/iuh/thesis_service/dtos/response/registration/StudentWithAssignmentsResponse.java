package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.*;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentWithAssignmentsResponse.java
 * @date 10/22/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentWithAssignmentsResponse {
    private String id;
    private StudentInfoResponse student;
    private List<InstructorDetailAssignmentResponse> instructorDetailAssignments;
    private String thesisWorkDirection;
}

