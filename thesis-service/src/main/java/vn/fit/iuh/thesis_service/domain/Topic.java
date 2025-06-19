package vn.fit.iuh.thesis_service.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;

import java.time.LocalDate;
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
public class Topic extends Auditable{
    @Id
    private String id;

    private String code;

    @Field(name = "student_id")
    private String studentId;

    private String title;

    @Field(name = "title_en")
    private String titleEn;

    private String description;

    private TopicStatus status;

    @Field(name = "submitted_at")
    private LocalDate submittedAt;

    @Field(name = "approved_at")
    private LocalDate approvedAt;
    
    @Field(name = "rejection_reason")
    private String rejectionReason;

}
