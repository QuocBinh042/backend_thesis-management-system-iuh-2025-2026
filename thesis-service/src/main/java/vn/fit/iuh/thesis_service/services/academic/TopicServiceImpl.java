package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
import vn.fit.iuh.thesis_service.domain.registration.TopicHistory;
import vn.fit.iuh.thesis_service.dtos.request.academic.TopicApprovalRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.TopicRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicResponse;
import vn.fit.iuh.thesis_service.mappers.academic.TopicMapper;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicServiceImpl.java
 * @date 6/8/2025 4:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicServiceImpl implements TopicService {
    private final TopicRepository topicRepository;
    private final TopicMapper topicMapper;
    private final PaginationService paginationService;

    @Override
    public TopicResponse create(TopicRequest request) {
        log.info("[CREATE] Creating topic, title={}, actorId={}", request.getTitle(), request.getActorId());
        
        Topic topic = topicMapper.toEntity(request);
        
        // Add creation history if actorId is provided
        if (request.getActorId() != null && !request.getActorId().isBlank()) {
            TopicHistory history = TopicHistory.builder()
                    .action(ActionType.CREATED)
                    .actorId(request.getActorId())
                    .note("Đề tài được tạo mới")
                    .createdAt(Instant.now())
                    .build();
            
            List<TopicHistory> histories = new ArrayList<>();
            histories.add(history);
            topic.setHistories(histories);
        }
        
        Topic savedTopic = topicRepository.save(topic);
        log.info("[CREATE] Topic created successfully, id={}", savedTopic.getId());
        
        return topicMapper.toResponse(savedTopic);
    }

    @Override
    public TopicResponse update(String id, TopicRequest request) {
        log.info("[UPDATE] Updating topic id={}, actorId={}", id, request.getActorId());
        
        Topic existingTopic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
        
        String oldTitle = existingTopic.getTitle();
        String oldTitleEn = existingTopic.getTitleEn();
        
        existingTopic.setTitle(request.getTitle());
        existingTopic.setTitleEn(request.getTitleEn());
        
        if (request.getActorId() != null && !request.getActorId().isBlank()) {
            TopicHistory history = TopicHistory.builder()
                    .action(ActionType.UPDATED)
                    .actorId(request.getActorId())
                    .oldTitle(oldTitle)
                    .oldTitleEn(oldTitleEn)
                    .note("Đề tài được cập nhật")
                    .createdAt(Instant.now())
                    .build();
            
            List<TopicHistory> histories = existingTopic.getHistories();
            if (histories == null) {
                histories = new ArrayList<>();
            }
            histories.add(history);
            existingTopic.setHistories(histories);
        }
        
        Topic savedTopic = topicRepository.save(existingTopic);
        log.info("[UPDATE] Topic updated successfully, id={}", savedTopic.getId());
        
        return topicMapper.toResponse(savedTopic);
    }

    @Override
    public void delete(String id) {
        if (!topicRepository.existsById(id)) {
            throw new RuntimeException("Topic not found");
        }
        topicRepository.deleteById(id);
    }

    @Override
    public TopicResponse findById(String id) {
        return topicRepository.findById(id)
                .map(topicMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
    }

    @Override
    public PaginationResponse<TopicResponse> findAll(int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<TopicResponse> topicPage = topicRepository.findAll(pageable)
                .map(topicMapper::toResponse);
        return paginationService.paginate(topicPage);
    }

    @Override
    public TopicDetailResponse getTopicDetail(String id) {
        log.info("[GET-TOPIC-DETAIL] Getting topic detail for id={}", id);
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found with id: " + id));
        
        return TopicDetailResponse.builder()
                .id(topic.getId())
                .title(topic.getTitle())
                .titleEn(topic.getTitleEn())
                .status(topic.getStatus())
                .histories(topic.getHistories() != null ? topic.getHistories() : new ArrayList<>())
                .createdAt(topic.getCreatedAt())
                .build();
    }

    @Override
    public TopicDetailResponse updateTopicStatus(String id, TopicApprovalRequest request) {
        log.info("[UPDATE-TOPIC-STATUS] Updating topic id={}, status={}, actorId={}",
                id, request.getStatus(), request.getActorId());

        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found with id: " + id));

        if (request.getStatus() == AssignmentStatus.APPROVED) {
            boolean isDuplicate = isDuplicateTitle(topic.getTitle(), id);
            if (isDuplicate) {
                List<TopicResponse> duplicateTopics = getDuplicateTopics(topic.getTitle(), id);
                String errorMessage = String.format("Topic title '%s' already exists for an approved topic. Duplicate topics found: %d", 
                        topic.getTitle(), duplicateTopics.size());
                throw new RuntimeException(errorMessage);
            }
        }

        AssignmentStatus oldStatus = topic.getStatus();
        AssignmentStatus newStatus = request.getStatus();
        topic.setStatus(newStatus);

        ActionType actionType = newStatus == AssignmentStatus.APPROVED
                ? ActionType.APPROVED
                : ActionType.REJECTED;

        TopicHistory history = TopicHistory.builder()
                .action(actionType)
                .actorId(request.getActorId())
                .note(request.getNote())
                .createdAt(Instant.now())
                .build();

        List<TopicHistory> histories = topic.getHistories();
        if (histories == null) {
            histories = new ArrayList<>();
        }
        histories.add(history);
        topic.setHistories(histories);

        Topic savedTopic = topicRepository.save(topic);
        log.info("[UPDATE-TOPIC-STATUS] Topic status updated successfully, id={}, oldStatus={}, newStatus={}",
                id, oldStatus, newStatus);

        return TopicDetailResponse.builder()
                .id(savedTopic.getId())
                .title(savedTopic.getTitle())
                .titleEn(savedTopic.getTitleEn())
                .status(savedTopic.getStatus())
                .histories(savedTopic.getHistories())
                .createdAt(savedTopic.getCreatedAt())
                .build();
    }

    @Override
    public boolean isDuplicateTitle(String title, String excludeId) {
        log.info("[CHECK-DUPLICATE-TITLE] Checking duplicate title: {}, excludeId: {}", title, excludeId);
        
        List<Topic> existingTopics = topicRepository.findByTitleAndStatus(title, AssignmentStatus.APPROVED);
        
        if (excludeId != null) {
            existingTopics = existingTopics.stream()
                    .filter(topic -> !topic.getId().equals(excludeId))
                    .collect(Collectors.toList());
        }
        
        boolean isDuplicate = !existingTopics.isEmpty();
        log.info("[CHECK-DUPLICATE-TITLE] Found {} existing topics with same title. Is duplicate: {}", 
                existingTopics.size(), isDuplicate);
        
        return isDuplicate;
    }

    @Override
    public List<TopicResponse> getDuplicateTopics(String title, String excludeId) {
        log.info("[GET-DUPLICATE-TOPICS] Getting duplicate topics for title: {}, excludeId: {}", title, excludeId);
        
        List<Topic> existingTopics = topicRepository.findByTitleAndStatus(title, AssignmentStatus.OFFICIAL);
        
        if (excludeId != null) {
            existingTopics = existingTopics.stream()
                    .filter(topic -> !topic.getId().equals(excludeId))
                    .collect(Collectors.toList());
        }
        
        List<TopicResponse> duplicateTopics = existingTopics.stream()
                .map(topic -> topicMapper.toResponse(topic))
                .collect(Collectors.toList());
        
        log.info("[GET-DUPLICATE-TOPICS] Found {} duplicate topics", duplicateTopics.size());
        return duplicateTopics;
    }

} 