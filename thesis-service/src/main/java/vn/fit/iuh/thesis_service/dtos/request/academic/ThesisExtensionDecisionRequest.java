package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisExtensionDecisionRequest.java
 * @date 11/10/2025 11:09 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ThesisExtensionDecisionRequest {
    private ExtensionStatus status;
    private String userId;
    private String note;
}

