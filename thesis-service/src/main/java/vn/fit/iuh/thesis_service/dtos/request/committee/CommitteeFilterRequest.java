package vn.fit.iuh.thesis_service.dtos.request.committee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeFilterRequest.java
 * @date 8/13/2025 7:03 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommitteeFilterRequest {
    private String period;
    private String degreeLevel;
    private String status;
    private String facultyId;
    private String type;

}
