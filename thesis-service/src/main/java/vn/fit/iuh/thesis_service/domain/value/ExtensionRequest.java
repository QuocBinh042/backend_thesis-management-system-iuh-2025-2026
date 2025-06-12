package vn.fit.iuh.thesis_service.domain.value;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ExtensionRequest.java
 * @date 6/10/2025 1:31 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExtensionRequest {

    private Instant requestDate;
    private ExtensionStatus status;

    private Instant approvedUntil;        // Deadline mới (nếu duyệt)

    private String approverId;            // Người duyệt
    private String reason;                // Lý do xin gia hạn
    private String rejectionNote;         // Lý do từ chối (nếu REJECTED)
    private String additionalProof;       // Minh chứng đính kèm (URL/FileId)
}
