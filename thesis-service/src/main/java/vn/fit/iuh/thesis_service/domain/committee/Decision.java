package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;

import java.time.Instant;
import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DecisionInfo.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "decisions")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Decision {
    @Id
    private String id;

    @Field (name = "period_id")
    private String periodId;

    @Field(name = "decision_number")
    private String decisionNumber;

    @Field(name = "decision_type")
    private DecisionType decisionType;

    @Field(name = "decision_date")
    private LocalDate decisionDate;

    @Field(name = "issued_by")
    private String issuedBy;

    private String evidence;

    private String content;

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;
}