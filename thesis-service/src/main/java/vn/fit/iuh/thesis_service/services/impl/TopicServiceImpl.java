package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Topic;
import vn.fit.iuh.thesis_service.dtos.request.TopicRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.TopicResponse;
import vn.fit.iuh.thesis_service.mappers.TopicMapper;
import vn.fit.iuh.thesis_service.repositories.TopicRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.TopicService;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicServiceImpl.java
 * @date 6/8/2025 4:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class TopicServiceImpl implements TopicService {
    private final TopicRepository topicRepository;
    private final TopicMapper topicMapper;
    private final PaginationService paginationService;

    @Override
    public TopicResponse create(TopicRequest request) {
        if (topicRepository.existsByTitle(request.getTitle())) {
            throw new IllegalArgumentException("Topic title already exists");
        }
        Topic entity = topicMapper.toEntity(request);
        return topicMapper.toResponse(topicRepository.save(entity));
    }

    @Override
    public TopicResponse update(String id, TopicRequest request) {
        Topic entity = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Topic not found"));
        Topic updated = topicMapper.toEntity(request);
        updated.setTopicId(id);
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
    public PaginationResponse<TopicResponse> findByDepartmentId(String departmentId, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<TopicResponse> topicPage = topicRepository.findByDepartmentId(departmentId, pageable)
                .map(topicMapper::toResponse);
        return paginationService.paginate(topicPage);
    }

    @Override
    public PaginationResponse<TopicResponse> findBySupervisorId(String supervisorId, int page, int pageSize) {
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<TopicResponse> topicPage = topicRepository.findBySupervisorId(supervisorId, pageable)
                .map(topicMapper::toResponse);
        return paginationService.paginate(topicPage);
    }
} 