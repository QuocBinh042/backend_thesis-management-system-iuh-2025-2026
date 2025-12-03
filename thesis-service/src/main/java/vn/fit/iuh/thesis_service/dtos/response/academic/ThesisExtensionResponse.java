package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorAssignmentInfo;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisExtensionResponse.java
 * @date 11/10/2025 11:12 AM
 * @project Thesis Management System
 * Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThesisExtensionResponse {
    private String id;
    private String studentId;
    private StudentInfoResponse student;
    private StageKey type;
    private ExtensionStatus status;
    private String reason;
    private List<String> documentIds;

    private String registrationId;
    private String topicId;
    private String topicTitle;
    private String topicTitleEn;
    private String thesisWorkDirection;
    private List<InstructorAssignmentInfo> instructors;

    private List<ThesisExtensionHistoryResponse> histories;
    
    private LocalDate deadline;
}

