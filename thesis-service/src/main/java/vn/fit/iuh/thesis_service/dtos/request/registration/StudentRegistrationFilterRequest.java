package vn.fit.iuh.thesis_service.dtos.request.registration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationFilterRequest.java
 * @date 8/14/2025 11:27 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentRegistrationFilterRequest {
    private String periodId;
    private String studentRole;
    private String facultyId;
}
