package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupFilterRequest.java
 * @date 8/10/2025 10:25 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassGroupFilterRequest {
    private String facultyId;
    private DegreeLevel degreeLevel;
    private String keyword;
}