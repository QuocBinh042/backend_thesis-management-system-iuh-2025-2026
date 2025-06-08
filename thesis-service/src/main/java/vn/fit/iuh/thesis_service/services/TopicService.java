package vn.fit.iuh.thesis_service.services;

import vn.fit.iuh.thesis_service.dtos.request.TopicRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.TopicResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicService.java
 * @date 6/8/2025 4:49 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

public interface TopicService {

    TopicResponse create(TopicRequest request);

    TopicResponse update(String id, TopicRequest request);

    void delete(String id);

    TopicResponse findById(String id);

    PaginationResponse<TopicResponse> findAll(int page, int pageSize);

    PaginationResponse<TopicResponse> findByDepartmentId(String departmentId, int page, int pageSize);

    PaginationResponse<TopicResponse> findBySupervisorId(String supervisorId, int page, int pageSize);
}
