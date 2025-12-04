package vn.fit.iuh.thesis_service.domain.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentType;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AdjustmentRequest.java
 * @date 12/3/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "adjustment_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdjustmentRequest {

    @Id
    private String id;

    @Field(name = "student_id")
    private String studentId;

    private AdjustmentType type;

    private AdjustmentStatus status;

    private String reason;

    @Field(name = "proposed_topic_title")
    private String proposedTopicTitle;

    @Field(name = "proposed_topic_title_en")
    private String proposedTopicTitleEn;

    @Field(name = "document_ids")
    private List<String> documentIds;

    private List<AdjustmentRequestHistory> histories;
}

