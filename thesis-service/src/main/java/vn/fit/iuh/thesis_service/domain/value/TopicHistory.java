package vn.fit.iuh.thesis_service.domain.value;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicHistory.java
 * @date 7/12/2025 8:15 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopicHistory {
    private ActionType action;

    @Field(name = "old_title")
    private String oldTitle;

    @Field(name = "old_title_en")
    private String oldTitleEn;

    @Field(name = "actor_id")
    private String actorId;

    @Field(name = "created_at")
    private Instant createdAt;

    private String note;
}