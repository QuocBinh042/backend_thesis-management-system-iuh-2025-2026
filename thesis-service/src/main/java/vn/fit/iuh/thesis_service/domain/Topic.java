package vn.fit.iuh.thesis_service.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;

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
public class Topic extends Auditable{
    @Id
    private String topicId;

    private String title;
    private String description;

    private String supervisorId;

    private TopicStatus status;

    private String departmentId;
}
