package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentType;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorAssignmentInfo;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AdjustmentRequestResponse.java
 * @date 12/3/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdjustmentRequestResponse {
    private String id;
    private String studentId;
    private StudentInfoResponse student;
    private AdjustmentType type;
    private AdjustmentStatus status;
    private String reason;
    private String proposedTopicTitle;
    private String proposedTopicTitleEn;
    private List<String> documentIds;

    private String registrationId;
    private String currentTopicId;
    private String currentTopicTitle;
    private String currentTopicTitleEn;
    private List<InstructorAssignmentInfo> currentInstructors;

    private List<AdjustmentRequestHistoryResponse> histories;
}

