package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.domain.committee.RoleAssignment;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionResponse.java
 * @date 8/1/2025 9:25 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommitteeSessionResponse {

    private String id;
    private String committeeId;
    private String studentId;
    private List<RoleAssignment> roleAssignments;
    private String scheduleInfoId;
    private SessionStatus status;
    private Double finalScore;
    private SessionResult finalResult;
    private String notes;  // Schedule notes (scheduledTime)
    private String scoringNotes;  // Scoring notes (ghi chú đánh giá)
    private String protocolFileId;  // File biên bản - minh chứng
}
