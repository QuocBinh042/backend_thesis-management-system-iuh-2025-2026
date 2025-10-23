package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.Data;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicApprovalRequest.java
 * @date 10/23/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
public class TopicApprovalRequest {
    private AssignmentStatus status; // APPROVED or REJECTED
    private String note; // Ghi chú khi duyệt hoặc từ chối
    private String actorId; // ID của người thực hiện duyệt
}

