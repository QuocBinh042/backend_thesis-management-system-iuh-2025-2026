package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentType;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AdjustmentRequestSubmitRequest.java
 * @date 12/3/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdjustmentRequestSubmitRequest {
    private String studentId;
    private AdjustmentType type;
    private String reason;
    private String proposedTopicTitle;
    private String proposedTopicTitleEn;
    private List<String> documentIds;
}

