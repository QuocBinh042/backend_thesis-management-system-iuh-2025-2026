package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;
import vn.fit.iuh.thesis_service.domain.TopicRegistration;
import vn.fit.iuh.thesis_service.dtos.request.TopicRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.TopicRegistrationCreateResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateTopicRegistrationException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.mappers.TopicRegistrationMapper;
import vn.fit.iuh.thesis_service.repositories.TopicRegistrationRepository;
import vn.fit.iuh.thesis_service.repositories.TopicRepository;
import vn.fit.iuh.thesis_service.services.TopicRegistrationService;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file TopicRegistrationServiceimpl.java
 * @date 7/8/2025 4:44 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class TopicRegistrationServiceImpl implements TopicRegistrationService {
    private final TopicRegistrationRepository topicRegistrationRepository;
    private final TopicRepository topicRepository;
    private final TopicRegistrationMapper topicRegistrationMapper;

    @Override
    public TopicRegistrationCreateResponse createTopicRegistration(TopicRegistrationCreateRequest request) {
        boolean isAlreadyRegistered = topicRegistrationRepository.existsByStudentIdAndRegistrationPeriodId(
                request.getStudentId(), request.getRegistrationPeriodId()
        );

        if (isAlreadyRegistered) {
            throw new DuplicateTopicRegistrationException("Bạn đã đăng ký đề tài trong đợt đăng ký này.");
        }
        TopicRegistration topicRegistration = topicRegistrationMapper.toEntity(request);

        topicRegistration.setStatus(TopicStatus.PENDING);
        Instant registeredAt = Instant.now();
        topicRegistration.setRegisteredAt(registeredAt);
        topicRegistration.setCurrentStep(2);
        topicRegistration = topicRegistrationRepository.save(topicRegistration);


        TopicRegistrationCreateResponse response = topicRegistrationMapper.toResponse(topicRegistration);
        return response;
    }

    @Override
    public List<TopicRegistrationCreateResponse> getTopicRegistrationById(String studentId) {
        List<TopicRegistration> registrations = topicRegistrationRepository
                .findAllByStudentIdOrderByRegisteredAtDesc(studentId);

        if (registrations.isEmpty()) {
            throw new NotFoundException("Không tìm thấy đăng ký đề tài nào cho sinh viên ID: " + studentId);
        }

        return registrations.stream()
                .map(topicRegistrationMapper::toResponse)
                .toList();
    }
}
