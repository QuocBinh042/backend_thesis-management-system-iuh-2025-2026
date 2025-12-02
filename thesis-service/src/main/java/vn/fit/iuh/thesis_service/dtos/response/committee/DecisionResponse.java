package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;

import java.time.LocalDate;
import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DecisionResponse.java
 * @date 8/1/2025 7:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DecisionResponse {
    private String id;
    private String periodId;
    private String decisionNumber;
    private DecisionType decisionType;
    private LocalDate decisionDate;
    private String issuedBy;
    private String evidence;
    private String content;
    private Instant createdAt;
}
