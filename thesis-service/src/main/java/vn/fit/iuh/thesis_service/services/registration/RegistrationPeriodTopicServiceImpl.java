package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.TopicStatus;
import vn.fit.iuh.thesis_service.domain.academic.Program;
import vn.fit.iuh.thesis_service.domain.registration.RegistrationPeriodTopic;
import vn.fit.iuh.thesis_service.domain.registration.TopicRegistration;
import vn.fit.iuh.thesis_service.dtos.request.registration.RegistrationPeriodTopicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicsGetUserByFacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicsResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorAssignmentInfoResponse;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.mappers.registration.RegistrationPeriodTopicMapper;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramRepository;
import vn.fit.iuh.thesis_service.repositories.registration.RegistrationPeriodTopicRepository;
import vn.fit.iuh.thesis_service.repositories.registration.TopicRegistrationRepository;
import vn.fit.iuh.thesis_service.services.academic.FacultyService;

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
    private final TopicRegistrationRepository topicRegistrationRepository;
    private final FacultyService facultyService;
    private final SupervisorAssignmentService supervisorAssignmentService;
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

        Instant startTime = request.getStartTime();
        Instant endTime = request.getEndTime();
        List<RegistrationPeriodTopic> existingPeriods = registrationPeriodTopicRepository.findByTimeOverlap(startTime, endTime, facultyId);

        if (!existingPeriods.isEmpty()) {
            throw new ConflictException("Đã có đợt đăng ký trong khoảng thời gian này.");
        }

        RegistrationPeriodTopic entity = periodTopicMapper.toEntity(request);

        entity.setFacultyId(facultyId);
        entity.setProgramIds(validProgramIds);
        entity.setActive(true);

        RegistrationPeriodTopic saved = registrationPeriodTopicRepository.save(entity);

        return periodTopicMapper.toCreateResponse(saved);
    }


    @Override
    @Scheduled(fixedRate = 10_000)
    public void autoCloseExpiredPeriods() {
        log.info("Scheduler is working at {}", Instant.now());
        Instant now = Instant.now();
        List<RegistrationPeriodTopic> activePeriods = registrationPeriodTopicRepository.findAllByActive(true);

        for (RegistrationPeriodTopic period : activePeriods) {
            if (period.getEndTime().isBefore(now)) {
                List<TopicRegistration> pendingRegistrations = topicRegistrationRepository
                        .findAllByRegistrationPeriodId(period.getId())
                        .stream()
                        .filter(reg -> reg.getStatus() == TopicStatus.PENDING)
                        .map(reg -> {
                            reg.setCurrentStep(3);
                            reg.setStatus(TopicStatus.PENDING);
                            return topicRegistrationRepository.save(reg);
                        })
                        .toList();

                period.setActive(false);
                registrationPeriodTopicRepository.save(period);

                log.info("Đã tự động đóng đợt đăng ký: {}", period.getName());
                log.info("Đã cập nhật {} đăng ký ở trạng thái PENDING sang bước 3.", pendingRegistrations.size());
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
                .map(topic -> {
                    RegistrationPeriodTopicsResponse dto = periodTopicMapper.toDto(topic);
                    FacultyResponse faculty = facultyService.findById(topic.getFacultyId());
                    dto.setFacultyName(faculty.getName());
                    return dto;
                })
                .collect(Collectors.toList());

        return PaginationResponse.<RegistrationPeriodTopicsResponse>builder()
                .currentPage(page)
                .pageSize(pageSize)
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .items(topics)
                .build();

    }

    public RegistrationPeriodTopicsGetUserByFacultyResponse getRegistrationPeriodTopicsByFacultyId(String facultyId, String sub) {
        List<SupervisorAssignmentInfoResponse> supervisorAssignmentInfoResponses = supervisorAssignmentService.findByStudentId(sub);
        if (supervisorAssignmentInfoResponses.isEmpty()) {
            log.warn("Không tìm thấy thông tin phân công giảng viên cho sinh viên với ID: {}", sub);
            throw new NotFoundException("Không tìm thấy thông tin phân công giảng viên cho sinh viên với ID: " + sub);
        }
        log.info("Thông tin phân công giảng viên cho sinh viên {}: ", sub);
        supervisorAssignmentInfoResponses.forEach(info -> log.info("Supervisor Assignment: {}", info.getSupervisorId()));
        RegistrationPeriodTopic latestActivePeriod = registrationPeriodTopicRepository
                .findFirstByFacultyIdAndActiveOrderByEndTimeDesc(facultyId, true);

        if (latestActivePeriod == null) {
            log.error("Không tìm thấy đợt đăng ký nào cho khoa với ID: {}", facultyId);
            throw new NotFoundException("Không tìm thấy đợt đăng ký nào cho khoa với ID: " + facultyId);
        }

        Instant now = Instant.now();
        if (now.isBefore(latestActivePeriod.getStartTime()) || now.isAfter(latestActivePeriod.getEndTime())) {
            log.warn("Đợt đăng ký đã hết hiệu lực hoặc chưa bắt đầu.");
            throw new NotFoundException("Hiện tại không có đợt đăng ký nào đang diễn ra.");
        }
        RegistrationPeriodTopicsGetUserByFacultyResponse response =
                periodTopicMapper.toGetUserByFacultyResponse(latestActivePeriod);
        Optional<SupervisorAssignmentInfoResponse> latestAssignment = supervisorAssignmentInfoResponses.stream()
                .filter(a -> a.getStatus() == AssignmentStatus.APPROVED)
                .findFirst();
        latestAssignment.ifPresent(assignment -> {
            log.info("Đợt đăng ký mới nhất cho sinh viên {}: {}", sub, assignment.getSupervisorId());

            SupervisorAssignmentInfoResponse.InstructorInfo sup = assignment.getSupervisor();

            RegistrationPeriodTopicsGetUserByFacultyResponse.Instructor mappedInstructor =
                    RegistrationPeriodTopicsGetUserByFacultyResponse.Instructor.builder()
                            .id(sup.getId())
                            .fullName(sup.getFullName())
                            .email(sup.getEmail())
                            .organization(sup.getOrganization())
                            .position(sup.getPosition())
                            .degrees(sup.getDegrees() != null
                                    ? sup.getDegrees().stream()
                                    .map(degree -> AcademicDegree.valueOf(degree.toString()))
                                    .toList()
                                    : null)
                            .isInternal(sup.getIsInternal())
                            .facultyName(sup.getFacultyName())
                            .build();

            response.setInstructors(List.of(mappedInstructor));
        });

        return response;
    }

}
