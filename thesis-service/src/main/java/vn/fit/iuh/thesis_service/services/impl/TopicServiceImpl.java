package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Topic;
import vn.fit.iuh.thesis_service.domain.value.TopicHistory;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;
import vn.fit.iuh.thesis_service.dtos.request.TopicRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.TopicResponse;
import vn.fit.iuh.thesis_service.mappers.TopicMapper;
import vn.fit.iuh.thesis_service.repositories.TopicRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.TopicService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;
import java.time.Instant;
import java.util.ArrayList;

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
    private final UserContextUtil userContextUtil;

    @Override
    public TopicResponse create(TopicRequest request) {
        Topic entity = topicMapper.toEntity(request);
        entity.setHistories(new ArrayList<>());
        TopicHistory history = TopicHistory.builder()
                .action(ActionType.CREATE)
                .createdAt(Instant.now())
                .actorId(request.getActorId())
                .note("Đăng ký đề tài")
                .build();
        entity.getHistories().add(history);
        return topicMapper.toResponse(topicRepository.save(entity));
    }

    @Override
    public TopicResponse update(String id, TopicRequest request) {
        Topic entity = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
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

} 