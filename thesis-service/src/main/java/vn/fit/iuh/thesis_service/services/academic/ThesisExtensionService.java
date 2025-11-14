package vn.fit.iuh.thesis_service.services.academic;

import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.dtos.request.academic.ThesisExtensionDecisionRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ThesisExtensionSubmitRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.ThesisExtensionResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisExtensionService.java
 * @date 11/10/2025 11:13 AM
 * @project Thesis Management System
 * Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface ThesisExtensionService {
    ThesisExtensionResponse submit(ThesisExtensionSubmitRequest request);

    ThesisExtensionResponse decide(String extensionId, ThesisExtensionDecisionRequest request);

    PaginationResponse<ThesisExtensionResponse> getExtensions(
            ExtensionStatus status,
            StageKey type,
            String cohortId,
            String majorId,
            String keyword,
            String studentId,
            int page,
            int pageSize);
}

