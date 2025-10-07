package vn.fit.iuh.thesis_service.services.committee;

import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeFilterRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeStatisticsRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeFilterResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeStatisticsResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeService.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface CommitteeService {

    CommitteeResponse create(CommitteeRequest request);

    CommitteeResponse update(String id, CommitteeRequest request);

    void delete(String id);

    CommitteeResponse findById(String id);

    PaginationResponse<CommitteeResponse> findAll(int page, int pageSize);

    PaginationResponse<CommitteeFilterResponse> findCommitteesWithFilters(
            CommitteeFilterRequest filterRequest,
            int page,
            int pageSize
    );
    CommitteeStatisticsResponse getStatistics(CommitteeStatisticsRequest request);
}