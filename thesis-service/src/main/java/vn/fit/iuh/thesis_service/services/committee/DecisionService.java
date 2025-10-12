package vn.fit.iuh.thesis_service.services.committee;

import vn.fit.iuh.thesis_service.dtos.request.committee.DecisionRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.DecisionResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DecisionService.java
 * @date 8/1/2025 7:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface DecisionService {
    DecisionResponse create(DecisionRequest request);

    DecisionResponse update(String id, DecisionRequest request);

    void delete(String id);

    DecisionResponse findById(String id);

    PaginationResponse<DecisionResponse> findAll(int page, int pageSize);

    List<DecisionResponse> findByPeriodId(String periodId);
}
