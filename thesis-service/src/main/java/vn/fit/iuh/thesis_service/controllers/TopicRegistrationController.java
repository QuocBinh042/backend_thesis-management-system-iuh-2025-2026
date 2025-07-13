package vn.fit.iuh.thesis_service.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.dtos.request.TopicRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.TopicRegistrationUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.TopicRegistrationCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.TopicRegistrationUpdateResponse;
import vn.fit.iuh.thesis_service.services.TopicRegistrationService;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicRegistrationController.java
 * @date 7/8/2025 4:42 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/topic-registrations")
public class TopicRegistrationController {
    private final TopicRegistrationService topicRegistrationService;


    @PostMapping()
    public ResponseEntity<TopicRegistrationCreateResponse> createTopicRegistration(
            @Valid @RequestBody TopicRegistrationCreateRequest request
    ) {
        TopicRegistrationCreateResponse response = topicRegistrationService.createTopicRegistration(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<List<TopicRegistrationCreateResponse>> getTopicRegistrationById(@PathVariable String studentId) {
        List<TopicRegistrationCreateResponse> response = topicRegistrationService.getTopicRegistrationById(studentId);
        return ResponseEntity.ok(response);
    }

    @PutMapping
    public ResponseEntity<TopicRegistrationUpdateResponse> updateTopicRegistration(
            @Valid
            @RequestBody TopicRegistrationUpdateRequest request) {
        TopicRegistrationUpdateResponse response = topicRegistrationService.updateTopicRegistration(request);
        return ResponseEntity.ok(response);
    }
}
