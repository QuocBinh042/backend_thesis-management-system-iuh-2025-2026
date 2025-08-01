package vn.fit.iuh.thesis_service.services.committee;

import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.comittee.CommitteeSessionResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionService.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CommitteeSessionService {

    CommitteeSessionResponse create(CommitteeSessionRequest request);

    CommitteeSessionResponse update(String id, CommitteeSessionRequest request);

    void delete(String id);

    CommitteeSessionResponse findById(String id);

    PaginationResponse<CommitteeSessionResponse> findAll(int page, int pageSize);
}