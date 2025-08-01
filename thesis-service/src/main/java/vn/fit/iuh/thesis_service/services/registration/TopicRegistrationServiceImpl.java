package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;
import vn.fit.iuh.thesis_service.domain.registration.TopicRegistration;
import vn.fit.iuh.thesis_service.dtos.request.registration.TopicRegistrationCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.TopicRegistrationUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.registration.TopicRegistrationCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.TopicRegistrationUpdateResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateTopicRegistrationException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.mappers.registration.TopicRegistrationMapper;
import vn.fit.iuh.thesis_service.repositories.registration.TopicRegistrationRepository;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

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

@Slf4j
@Service
@RequiredArgsConstructor
public class TopicRegistrationServiceImpl implements TopicRegistrationService {
    private final TopicRegistrationRepository topicRegistrationRepository;
    private final TopicRepository topicRepository;
    private final TopicRegistrationMapper topicRegistrationMapper;
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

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

        log.info("Lấy danh sách đăng ký đề tài cho sinh viên ID: {}", studentId);
        registrations.forEach(System.out::println);

        if (registrations.isEmpty()) {
            throw new NotFoundException("Không tìm thấy đăng ký đề tài nào cho sinh viên ID: " + studentId);
        }

        return registrations.stream()
                .map(topicRegistrationMapper::toResponse)
                .toList();
    }

    @Override
    public TopicRegistrationUpdateResponse updateTopicRegistration(TopicRegistrationUpdateRequest request) {
        FetcherUserByIdRequest fetcherUserByIdRequest = FetcherUserByIdRequest.newBuilder()
                .setId(request.getStudentId())
                .build();
        FetcherUserByIdResponse fetcherUserByIdResponse = studentServiceBlockingStub.fetcherUserById(fetcherUserByIdRequest);
        log.info("Lấy thông tin sinh viên ID: {}", fetcherUserByIdResponse);

        if (fetcherUserByIdResponse == null || !fetcherUserByIdResponse.getId().equals(request.getStudentId())) {
            throw new NotFoundException("Không tìm thấy sinh viên với ID: " + request.getStudentId());
        }
        return null;
    }
}
