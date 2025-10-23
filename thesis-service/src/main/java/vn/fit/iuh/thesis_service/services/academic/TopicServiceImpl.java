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
        Topic topic = topicMapper.toEntity(request);
        return topicMapper.toResponse(topicRepository.save(topic));
    }

    @Override
    public TopicResponse update(String id, TopicRequest request) {
        if (!topicRepository.existsById(id)) {
            throw new RuntimeException("Topic not found");
        }
        Topic updated = topicMapper.toEntity(request);
        updated.setId(id);
        return topicMapper.toResponse(topicRepository.save(updated));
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
        
        // Update status
        AssignmentStatus oldStatus = topic.getStatus();
        AssignmentStatus newStatus = request.getStatus();
        topic.setStatus(newStatus);
        
        // Determine action type based on status
        ActionType actionType = newStatus == AssignmentStatus.APPROVED 
                ? ActionType.APPROVED 
                : ActionType.REJECTED;
        
        // Add history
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

} 