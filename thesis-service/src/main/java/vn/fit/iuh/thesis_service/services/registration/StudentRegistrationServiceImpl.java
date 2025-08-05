package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.request.registration.StudentRegistrationRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationResponse;
import vn.fit.iuh.thesis_service.mappers.registration.StudentRegistrationMapper;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentRegistrationServiceImpl.java
 * @date 8/4/2025 10:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentRegistrationServiceImpl implements StudentRegistrationService {
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final StudentRegistrationMapper studentRegistrationMapper;
    private final PaginationService paginationService;

    @Override
    public StudentRegistrationResponse create(StudentRegistrationRequest request) {
        log.info("Creating student registration for studentId: {}, topicId: {}",
                request.getStudentId(), request.getTopicId());

        StudentRegistration entity = studentRegistrationMapper.toEntity(request);
        StudentRegistration savedEntity = studentRegistrationRepository.save(entity);
        StudentRegistrationResponse response = studentRegistrationMapper.toResponse(savedEntity);

        log.info("Successfully created student registration with id: {}",
                response.getId());
        return response;
    }

    @Override
    public StudentRegistrationResponse update(String id, StudentRegistrationRequest request) {
        log.info("Updating student registration with id: {}", id);

        StudentRegistration entity = studentRegistrationRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Student Registration not found with id: {}", id);
                    return new RuntimeException("Student Registration not found");
                });

        StudentRegistration updated = studentRegistrationMapper.toEntity(request);
        updated.setId(id);

        StudentRegistration savedEntity = studentRegistrationRepository.save(updated);
        StudentRegistrationResponse response = studentRegistrationMapper.toResponse(savedEntity);

        log.info("Successfully updated student registration with id: {}",
                response.getId());
        return response;
    }

    @Override
    public void delete(String id) {
        log.info("Deleting student registration with id: {}", id);

        if (!studentRegistrationRepository.existsById(id)) {
            log.error("Student Registration not found with id: {} for deletion", id);
            throw new RuntimeException("Student Registration not found");
        }

        studentRegistrationRepository.deleteById(id);
        log.info("Successfully deleted student registration with id: {}", id);
    }

    @Override
    public StudentRegistrationResponse findById(String id) {
        log.info("Finding student registration with id: {}", id);

        StudentRegistrationResponse response = studentRegistrationRepository.findById(id)
                .map(studentRegistrationMapper::toResponse)
                .orElseThrow(() -> {
                    log.error("Student Registration not found with id: {}", id);
                    return new RuntimeException("Student Registration not found");
                });

        log.info("Successfully found student registration with id: {}, studentId: {}",
                response.getId(), response.getStudentId());
        return response;
    }

    @Override
    public PaginationResponse<StudentRegistrationResponse> findAll(int page, int pageSize) {
        log.info("Finding all student registrations with page: {}, pageSize: {}", page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<StudentRegistrationResponse> registrationPage = studentRegistrationRepository.findAll(pageable)
                .map(studentRegistrationMapper::toResponse);
        PaginationResponse<StudentRegistrationResponse> response = paginationService.paginate(registrationPage);

        log.info("Successfully retrieved student registrations, total elements: {}, total pages: {}",
                response.getTotalElements(), response.getTotalPages());
        return response;
    }
}