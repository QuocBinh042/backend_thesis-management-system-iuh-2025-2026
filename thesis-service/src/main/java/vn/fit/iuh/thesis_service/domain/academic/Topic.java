package vn.fit.iuh.thesis_service.domain.academic;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.registration.TopicHistory;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Topic.java
 * @date 6/8/2025 4:19 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document("topics")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Topic {
    @Id
    private String id;

    private String title;

    @Field(name = "title_en")
    private String titleEn;

    private AssignmentStatus status;

    private List<TopicHistory> histories;

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;
}
