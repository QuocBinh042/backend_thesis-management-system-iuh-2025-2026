package vn.fit.iuh.thesis_service.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
public class TopicResponse {
    private String id;
    private String code;
    private String studentId;
    private String title;
    private String titleEn;
    private String description;
    private TopicStatus status;
    private LocalDate submittedAt;
    private LocalDate approvedAt;
    private String rejectionReason;
    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
} 