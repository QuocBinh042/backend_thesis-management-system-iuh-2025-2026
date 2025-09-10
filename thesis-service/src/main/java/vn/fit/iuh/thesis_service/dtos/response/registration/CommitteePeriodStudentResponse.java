package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteePeriodStudentResponse.java
 * @date 9/10/2025 8:19 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommitteePeriodStudentResponse {
    private String id;
    private String personCode;
    private String fullName;
    private String email;
    private String facultyName;
    private String majorName;
    private String classGroup;
}