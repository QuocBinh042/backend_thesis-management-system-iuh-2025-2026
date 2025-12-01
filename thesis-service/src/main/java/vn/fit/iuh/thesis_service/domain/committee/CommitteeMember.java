package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeMember.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Document(collection = "committee_members")
public class CommitteeMember {
    @Id
    private String id;

    @Field(name = "committee_id")
    private String committeeId;

    @Field(name = "user_id")
    private String userId;

    @Field(name = "invited_at")
    private LocalDateTime invitedAt;

    private MemberStatus status;

    private String notes;

    @Field(name = "available_schedules")
    @Builder.Default
    private List<AvailableSchedule> availableSchedules = new ArrayList<>();
}