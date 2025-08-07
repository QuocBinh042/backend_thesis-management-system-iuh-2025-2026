package vn.fit.iuh.thesis_service.services.evaluation;

import vn.fit.iuh.thesis_service.dtos.request.evaluation.CriteriaItemRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.CriteriaItemResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CriteriaItemService.java
 * @date 8/1/2025 9:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CriteriaItemService {

    CriteriaItemResponse create(CriteriaItemRequest request);

    CriteriaItemResponse update(String id, CriteriaItemRequest request);

    void delete(String id);

    CriteriaItemResponse findById(String id);

    PaginationResponse<CriteriaItemResponse> findAll(int page, int pageSize);
}