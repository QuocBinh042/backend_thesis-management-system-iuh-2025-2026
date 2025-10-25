package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ApprovalHistory.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalHistory {
    private ActionType action;

    @Field(name = "actor_id")
    private String actorId;

    @Field(name = "previous_status")
    private AssignmentStatus previousStatus;

    @Field(name = "new_status")
    private AssignmentStatus newStatus;

    private String note;

    @Field(name = "created_at")
    private Instant createdAt;
}

