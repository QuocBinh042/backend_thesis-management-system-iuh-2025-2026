package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeStatisticsResponse.java
 * @date 8/13/2025 8:51 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommitteeStatisticsResponse {
    private int totalCommittees;
    private int activeCommittees;
    private int completedCommittees;
    private int totalStudents;
    private int passedStudents;
    private int failedStudents;
    private int totalSessions;
    private int upcomingSessions;
    private int completedSessions;
    private int totalDecisions;
    private int establishmentDecisions;
    private int resultDecisions;
}