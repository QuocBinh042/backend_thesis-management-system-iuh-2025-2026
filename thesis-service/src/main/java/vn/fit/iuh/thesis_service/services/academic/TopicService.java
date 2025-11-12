package vn.fit.iuh.thesis_service.services.academic;

import java.util.List;

import vn.fit.iuh.thesis_service.dtos.request.academic.TopicApprovalRequest;
import java.util.List;

import vn.fit.iuh.thesis_service.dtos.request.academic.TopicApprovalRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.TopicRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicDuplicateCheckResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicResponse;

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
    
    TopicDetailResponse getTopicDetail(String id);

    TopicDetailResponse updateTopicStatus(String id, TopicApprovalRequest request);

    boolean isDuplicateTitle(String title, String excludeId);

    List<TopicResponse> getDuplicateTopics(String title, String excludeId);

    TopicDuplicateCheckResponse checkDuplicateTopics(String topicId);

    }
