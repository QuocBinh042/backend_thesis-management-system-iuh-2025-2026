package vn.fit.iuh.thesis_service.domain.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentStatus;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AdjustmentRequestHistory.java
 * @date 12/3/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdjustmentRequestHistory {

    private String action;

    private AdjustmentStatus status;

    @Field(name = "actor_id")
    private String actorId;

    private String note;

    @Field(name = "created_at")
    private Instant createdAt;
}

