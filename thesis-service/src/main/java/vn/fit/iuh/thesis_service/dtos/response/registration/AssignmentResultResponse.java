package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AssignmentResultResponse.java
 * @date 10/23/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentResultResponse {
    private String studentId;
    private String studentName;
    private List<InstructorAssignmentResponse> assignments;
    private boolean success;
    private String message;

    public static AssignmentResultResponse success(String studentId, String studentName, List<InstructorAssignmentResponse> assignments) {
        return AssignmentResultResponse.builder()
                .studentId(studentId)
                .studentName(studentName)
                .assignments(assignments)
                .success(true)
                .message("Phân công thành công")
                .build();
    }

    public static AssignmentResultResponse failed(String studentId, String studentName, String errorMessage) {
        return AssignmentResultResponse.builder()
                .studentId(studentId)
                .studentName(studentName)
                .success(false)
                .message(errorMessage)
                .build();
    }
}

