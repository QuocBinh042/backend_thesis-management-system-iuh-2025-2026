package vn.fit.iuh.thesis_service.services.academic;

import vn.fit.iuh.thesis_service.constants.enums.AdjustmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentType;
import vn.fit.iuh.thesis_service.dtos.request.academic.AdjustmentRequestDecisionRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.AdjustmentRequestSubmitRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AdjustmentRequestResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AdjustmentRequestService.java
 * @date 12/3/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface AdjustmentRequestService {

    PaginationResponse<AdjustmentRequestResponse> getRequests(
            AdjustmentStatus status,
            AdjustmentType type,
            String cohortId,
            String majorId,
            String keyword,
            String studentId,
            int page,
            int pageSize);

    AdjustmentRequestResponse submit(AdjustmentRequestSubmitRequest request);

    AdjustmentRequestResponse decide(String requestId, AdjustmentRequestDecisionRequest request);

    PaginationResponse<AdjustmentRequestResponse> getAll(
            String studentId,
            AdjustmentStatus status,
            AdjustmentType type,
            String keyword,
            int page,
            int pageSize);
}

