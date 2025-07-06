package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.Program;
import vn.fit.iuh.thesis_service.domain.RegistrationPeriodTopic;
import vn.fit.iuh.thesis_service.dtos.request.RegistrationPeriodTopicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.RegistrationPeriodTopicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.RegistrationPeriodTopicsResponse;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.mappers.RegistrationPeriodTopicMapper;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;
import vn.fit.iuh.thesis_service.repositories.RegistrationPeriodTopicRepository;
import vn.fit.iuh.thesis_service.services.RegistrationPeriodTopicService;

import javax.annotation.Nullable;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RegistrationPeriodTopicServiceImpl.java
 * @date 7/6/2025 12:36 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationPeriodTopicServiceImpl implements RegistrationPeriodTopicService {
    private final RegistrationPeriodTopicRepository registrationPeriodTopicRepository;
    private final ProgramRepository programRepository;
    private final RegistrationPeriodTopicMapper periodTopicMapper;

    @Override
    public RegistrationPeriodTopicCreateResponse createRegistrationPeriodTopic(
            RegistrationPeriodTopicCreateRequest request,
            @Nullable String facultyIdFromUser) {

        String facultyId = Optional.ofNullable(facultyIdFromUser)
                .filter(id -> !id.isBlank())
                .or(() -> Optional.ofNullable(request.getFacultyId())
                        .filter(id -> !id.isBlank()))
                .orElseThrow(() -> new NotFoundException("Không xác định được khoa (facultyId)."));

        List<String> programIds = request.getProgramIds();
        List<String> validProgramIds = programRepository.findAllById(programIds)
                .stream()
                .map(Program::getId)
                .toList();

        List<String> invalidIds = programIds.stream()
                .filter(id -> !validProgramIds.contains(id))
                .toList();

        if (!invalidIds.isEmpty()) {
            log.error("Invalid program IDs: {}", invalidIds);
            throw new NotFoundException("Không tìm thấy chương trình với ID: " + String.join(", ", invalidIds));
        }

        RegistrationPeriodTopic entity = periodTopicMapper.toEntity(request);

        entity.setFacultyId(facultyId);
        entity.setProgramIds(validProgramIds);
        entity.setActive(true);

        RegistrationPeriodTopic saved = registrationPeriodTopicRepository.save(entity);

        return periodTopicMapper.toCreateResponse(saved);
    }


    @Override
    @Scheduled(fixedRate = 3600000)
    public void autoCloseExpiredPeriods() {
        log.info("Scheduler is working at {}", Instant.now());
        Instant now = Instant.now();
        List<RegistrationPeriodTopic> activePeriods = registrationPeriodTopicRepository.findAllByActive(true);

        for (RegistrationPeriodTopic period : activePeriods) {
            if (period.getEndTime().isBefore(now)) {
                period.setActive(false);
                registrationPeriodTopicRepository.save(period);
                log.info("Đã tự động đóng đợt đăng ký: {}", period.getName());
            }
        }
    }

    @Override
    public PaginationResponse<RegistrationPeriodTopicsResponse> getAllRegistrationPeriodTopics(int page, int pageSize, String sortBy, String sortDir, @Nullable String facultyId) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(direction, sortBy));
        Page<RegistrationPeriodTopic> result;
        if (facultyId != null && !facultyId.isBlank()) {
            result = registrationPeriodTopicRepository.findAllByFacultyId(facultyId, pageable);
        } else {
            result = registrationPeriodTopicRepository.findAll(pageable);
        }
        List<RegistrationPeriodTopicsResponse> topics = result.getContent()
                .stream()
                .map(periodTopicMapper::toDto)
                .collect(Collectors.toList());
        return PaginationResponse.<RegistrationPeriodTopicsResponse>builder()
                .currentPage(page)
                .pageSize(pageSize)
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .items(topics)
                .build();

    }
}
