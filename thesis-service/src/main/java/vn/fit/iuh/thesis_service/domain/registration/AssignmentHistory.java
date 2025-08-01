package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file HistoryEntry.java
 * @date 6/30/2025 5:47 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@EqualsAndHashCode(callSuper = false)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentHistory {
    private ActionType action;
    @Field(name = "actor_id")
    private String actorId;
    private String note;
    @Field(name = "created_at")
    private Instant createdAt;
    @Field(name = "old_supervisor_id")
    private String oldSupervisorId;
}