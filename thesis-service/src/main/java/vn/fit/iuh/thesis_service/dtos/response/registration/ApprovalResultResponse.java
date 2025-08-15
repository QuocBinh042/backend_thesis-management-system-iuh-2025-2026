package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ApprovalResultResponse.java
 * @date 7/8/2025 12:13 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalResultResponse {
    private boolean approved;
    private String reason;
    private double addValue;
    private boolean doctoral;

    public static ApprovalResultResponse approved(double addValue, boolean isDoctoral) {
        return new ApprovalResultResponse(true, "Đủ điều kiện duyệt", addValue, isDoctoral);
    }

    public static ApprovalResultResponse rejected(String reason) {
        return new ApprovalResultResponse(false, reason, 0.0, false);
    }
}
