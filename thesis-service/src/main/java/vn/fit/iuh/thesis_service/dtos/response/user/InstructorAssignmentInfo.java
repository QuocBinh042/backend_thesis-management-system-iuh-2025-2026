package vn.fit.iuh.thesis_service.dtos.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentInfo.java
 * @date 10/8/2025 4:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorAssignmentInfo {
    private List<String> degrees;
    private String instructorName;
    private String mode;
    private String organization;
}

