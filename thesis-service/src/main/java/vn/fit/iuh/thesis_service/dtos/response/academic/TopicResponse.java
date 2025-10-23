package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.registration.TopicHistory;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicResponse.java
 * @date 6/8/2025 5:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopicResponse {
    private String id;
    private String title;
    private String titleEn;
    private AssignmentStatus status;
    private List<TopicHistory> histories;
    private Instant createdAt;
}