package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeParticipantResponse.java
 * @date 11/15/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommitteeParticipantResponse {
    private String studentId;
    private String studentName;
    private String studentCode;
    private String majorName;
    private String topicTitle;
    private String recognitionDecision;
    private LocalDate recognitionDate;
    private String decisionNumber;
    private LocalDate decisionDate;
    private String result;
    private Boolean isLate;
    private Integer lateDays;
    private LocalDate deadline;
}

