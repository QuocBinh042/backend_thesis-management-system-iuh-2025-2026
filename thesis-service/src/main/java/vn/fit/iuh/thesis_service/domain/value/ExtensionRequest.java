package vn.fit.iuh.thesis_service.domain.value;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;
import org.springframework.data.mongodb.core.mapping.Field;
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

    @Field(name = "request_date")
    private Instant requestDate;

    private ExtensionStatus status;

    @Field(name = "approved_until")
    private Instant approvedUntil;        // Deadline mới (nếu duyệt)

    @Field(name = "approver_id")
    private String approverId;       

    private String reason;                // Lý do xin gia hạn

    @Field(name = "rejection_note")
    private String rejectionNote;         // Lý do từ chối (nếu REJECTED)

    @Field(name = "additional_proof")
    private String additionalProof;       // Minh chứng đính kèm (URL/FileId)
}
