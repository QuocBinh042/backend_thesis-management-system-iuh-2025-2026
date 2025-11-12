package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisExtensionHistoryResponse.java
 * @date 11/10/2025 11:11 AM
 * @project Thesis Management System
 * Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ThesisExtensionHistoryResponse {
    private String action;
    private ExtensionStatus status;
    private String actorId;
    private String note;
    private Instant createdAt;
}

