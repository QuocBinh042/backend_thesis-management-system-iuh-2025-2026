package vn.fit.iuh.thesis_service.controllers.academic;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicController.java
 * @date 6/8/2025 5:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.academic.TopicApprovalRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.TopicApprovalRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.TopicRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicDuplicateCheckResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicResponse;
import vn.fit.iuh.thesis_service.services.academic.TopicService;

@RestController
@RequestMapping("/topics")
@RequiredArgsConstructor
public class TopicController {
    private final TopicService topicService;

    @PostMapping
    public ResponseEntity<TopicResponse> create(@RequestBody TopicRequest request) {
        return ResponseEntity.ok(topicService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TopicResponse> update(@PathVariable String id, @RequestBody TopicRequest request) {
        return ResponseEntity.ok(topicService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        topicService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TopicResponse> findById(@PathVariable String id) {
        return ResponseEntity.ok(topicService.findById(id));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<TopicResponse>> findAll(
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize) {
        return ResponseEntity.ok(topicService.findAll(page, pageSize));
    }

    @GetMapping("/{id}/detail")
    public ResponseEntity<TopicDetailResponse> getTopicDetail(@PathVariable String id) {
        return ResponseEntity.ok(topicService.getTopicDetail(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<TopicDetailResponse> updateTopicStatus(
            @PathVariable String id,
            @RequestBody TopicApprovalRequest request) {
        return ResponseEntity.ok(topicService.updateTopicStatus(id, request));
    }

    @GetMapping("/{id}/duplicates")
    public ResponseEntity<TopicDuplicateCheckResponse> checkTopicDuplicates(@PathVariable String id) {
        return ResponseEntity.ok(topicService.checkDuplicateTopics(id));
    }

}
