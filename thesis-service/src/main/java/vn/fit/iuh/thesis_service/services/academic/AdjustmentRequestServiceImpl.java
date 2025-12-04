package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.AdjustmentType;
import vn.fit.iuh.thesis_service.domain.academic.AdjustmentRequest;
import vn.fit.iuh.thesis_service.domain.academic.AdjustmentRequestHistory;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.request.academic.AdjustmentRequestDecisionRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.AdjustmentRequestSubmitRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AdjustmentRequestHistoryResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.AdjustmentRequestResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorAssignmentInfo;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.repositories.academic.AdjustmentRequestRepository;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.UserTransformationService;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file AdjustmentRequestServiceImpl.java
 * @date 12/3/2025 5:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AdjustmentRequestServiceImpl implements AdjustmentRequestService {

    private static final String HISTORY_ACTION_SUBMITTED = "SUBMITTED";
    private static final String HISTORY_ACTION_DECIDED = "DECIDED";

    private final AdjustmentRequestRepository adjustmentRequestRepository;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final PaginationService paginationService;
    private final UserTransformationService userTransformationService;

    @Override
    public PaginationResponse<AdjustmentRequestResponse> getRequests(
            AdjustmentStatus status,
            AdjustmentType type,
            String cohortId,
            String majorId,
            String keyword,
            String studentId,
            int page,
            int pageSize) {

        List<AdjustmentRequest> requests = fetchRequests(status, type);

        if (cohortId != null && !cohortId.isBlank()
                && majorId != null && !majorId.isBlank()) {
            List<String> studentIds = userTransformationService.getStudentIdsByCohortAndMajor(cohortId, majorId);
            if (studentIds.isEmpty()) {
                return paginationService.paginate(Collections.emptyList(), page, pageSize);
            }

            List<AdjustmentRequest> filteredByStudent = requests.stream()
                    .filter(request -> studentIds.contains(request.getStudentId()))
                    .collect(Collectors.toList());

            requests = filteredByStudent;
        }

        if (studentId != null && !studentId.isBlank()) {
            String trimmedStudentId = studentId.trim();
            requests = requests.stream()
                    .filter(request -> trimmedStudentId.equals(request.getStudentId()))
                    .collect(Collectors.toList());
        }

        if (requests.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        List<AdjustmentRequestResponse> responses = requests.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        if (keyword != null && !keyword.trim().isEmpty()) {
            String normalizedKeyword = keyword.trim().toLowerCase();
            responses = responses.stream()
                    .filter(response -> matchesKeyword(response, normalizedKeyword))
                    .collect(Collectors.toList());
        }

        return paginationService.paginate(responses, page, pageSize);
    }

    @Override
    public AdjustmentRequestResponse submit(AdjustmentRequestSubmitRequest request) {
        log.info("[SUBMIT-ADJUSTMENT] Submitting adjustment request for studentId={}, type={}", 
                request.getStudentId(), request.getType());

        studentRegistrationRepository
                .findTopByStudentIdOrderByAssignedDateDesc(request.getStudentId())
                .orElseThrow(() -> new ConflictException("Không tìm thấy đăng ký hiện tại của học viên."));

        long pendingCount = adjustmentRequestRepository.countByStudentIdAndTypeAndStatus(
                request.getStudentId(),
                request.getType(),
                AdjustmentStatus.PENDING
        );

        if (pendingCount > 0) {
            throw new ConflictException("Bạn đã có yêu cầu đang chờ xử lý. Vui lòng đợi kết quả trước khi gửi yêu cầu mới.");
        }

        AdjustmentRequest newRequest = AdjustmentRequest.builder()
                .studentId(request.getStudentId())
                .type(request.getType())
                .reason(request.getReason())
                .proposedTopicTitle(request.getProposedTopicTitle())
                .proposedTopicTitleEn(request.getProposedTopicTitleEn())
                .documentIds(request.getDocumentIds())
                .status(AdjustmentStatus.PENDING)
                .histories(List.of(AdjustmentRequestHistory.builder()
                        .action(HISTORY_ACTION_SUBMITTED)
                        .status(AdjustmentStatus.PENDING)
                        .note("Yêu cầu điều chỉnh đã được gửi.")
                        .createdAt(Instant.now())
                        .build()))
                .build();

        AdjustmentRequest savedRequest = adjustmentRequestRepository.save(newRequest);
        log.info("[SUBMIT-ADJUSTMENT] Request submitted successfully, id={}", savedRequest.getId());
        return mapToResponse(savedRequest);
    }

    @Override
    public AdjustmentRequestResponse decide(String requestId, AdjustmentRequestDecisionRequest request) {
        log.info("[DECIDE-ADJUSTMENT] Deciding adjustment request id={}, status={}", requestId, request.getStatus());

        AdjustmentRequest existingRequest = adjustmentRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("AdjustmentRequest", "id", requestId));

        if (existingRequest.getStatus() != AdjustmentStatus.PENDING) {
            throw new ConflictException("Yêu cầu điều chỉnh đã được xử lý.");
        }

        existingRequest.setStatus(request.getStatus());

        List<AdjustmentRequestHistory> histories = existingRequest.getHistories();
        if (histories == null) {
            histories = new ArrayList<>();
            existingRequest.setHistories(histories);
        }

        histories.add(AdjustmentRequestHistory.builder()
                .action(HISTORY_ACTION_DECIDED)
                .status(request.getStatus())
                .actorId(request.getUserId())
                .note(request.getNote())
                .createdAt(Instant.now())
                .build());

        AdjustmentRequest updatedRequest = adjustmentRequestRepository.save(existingRequest);
        log.info("[DECIDE-ADJUSTMENT] Request id={} decided with status={}", requestId, request.getStatus());
        return mapToResponse(updatedRequest);
    }

    @Override
    public PaginationResponse<AdjustmentRequestResponse> getAll(
            String studentId,
            AdjustmentStatus status,
            AdjustmentType type,
            String keyword,
            int page,
            int pageSize) {
        List<AdjustmentRequest> requests = adjustmentRequestRepository.findAll();

        if (studentId != null && !studentId.isBlank()) {
            requests = requests.stream()
                    .filter(req -> req.getStudentId().equals(studentId))
                    .collect(Collectors.toList());
        }
        if (status != null) {
            requests = requests.stream()
                    .filter(req -> req.getStatus() == status)
                    .collect(Collectors.toList());
        }
        if (type != null) {
            requests = requests.stream()
                    .filter(req -> req.getType() == type)
                    .collect(Collectors.toList());
        }

        List<AdjustmentRequestResponse> responses = requests.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        if (keyword != null && !keyword.isBlank()) {
            String lowerCaseKeyword = keyword.toLowerCase();
            responses = responses.stream()
                    .filter(res -> res.getReason().toLowerCase().contains(lowerCaseKeyword) ||
                            (res.getStudent() != null && res.getStudent().getFullName().toLowerCase().contains(lowerCaseKeyword)) ||
                            (res.getCurrentTopicTitle() != null && res.getCurrentTopicTitle().toLowerCase().contains(lowerCaseKeyword)) ||
                            (res.getProposedTopicTitle() != null && res.getProposedTopicTitle().toLowerCase().contains(lowerCaseKeyword)))
                    .collect(Collectors.toList());
        }

        return paginationService.paginate(responses, page, pageSize);
    }

    private AdjustmentRequestResponse mapToResponse(AdjustmentRequest request) {
        List<AdjustmentRequestHistoryResponse> historyResponses = Collections.emptyList();
        if (request.getHistories() != null) {
            historyResponses = request.getHistories()
                    .stream()
                    .map(history -> AdjustmentRequestHistoryResponse.builder()
                            .action(history.getAction())
                            .status(history.getStatus())
                            .actorId(history.getActorId())
                            .note(history.getNote())
                            .createdAt(history.getCreatedAt())
                            .build())
                    .collect(Collectors.toList());
        }

        StudentInfoResponse studentInfo = null;
        try {
            studentInfo = userTransformationService.getStudentInfoById(request.getStudentId());
        } catch (Exception ex) {
            log.warn("[ADJUSTMENT-REQUEST] Unable to fetch student info for id={}", request.getStudentId(), ex);
        }

        String registrationId = null;
        String currentTopicId = null;
        String currentTopicTitle = null;
        String currentTopicTitleEn = null;
        List<InstructorAssignmentInfo> currentInstructors = Collections.emptyList();

        try {
            StudentRegistration registration = studentRegistrationRepository
                    .findTopByStudentIdOrderByAssignedDateDesc(request.getStudentId())
                    .orElse(null);

            if (registration != null) {
                registrationId = registration.getId();

                StudentRegistrationDetailResponse registrationDetail =
                        userTransformationService.buildStudentRegistrationDetailResponse(registration);

                if (registrationDetail != null) {
                    currentTopicId = registrationDetail.getTopicId();
                    currentTopicTitle = registrationDetail.getTopicTitle();
                    currentTopicTitleEn = registrationDetail.getTopicTitleEn();
                    if (registrationDetail.getInstructors() != null) {
                        currentInstructors = new ArrayList<>(registrationDetail.getInstructors());
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("[ADJUSTMENT-REQUEST] Unable to fetch registration info for studentId={}", request.getStudentId(), ex);
        }

        List<String> documentIds = request.getDocumentIds() != null
                ? new ArrayList<>(request.getDocumentIds())
                : Collections.emptyList();

        return AdjustmentRequestResponse.builder()
                .id(request.getId())
                .studentId(request.getStudentId())
                .student(studentInfo)
                .type(request.getType())
                .status(request.getStatus())
                .reason(request.getReason())
                .proposedTopicTitle(request.getProposedTopicTitle())
                .proposedTopicTitleEn(request.getProposedTopicTitleEn())
                .documentIds(documentIds)
                .registrationId(registrationId)
                .currentTopicId(currentTopicId)
                .currentTopicTitle(currentTopicTitle)
                .currentTopicTitleEn(currentTopicTitleEn)
                .currentInstructors(currentInstructors)
                .histories(historyResponses)
                .build();
    }

    private List<AdjustmentRequest> fetchRequests(AdjustmentStatus status, AdjustmentType type) {
        if (status != null && type != null) {
            return adjustmentRequestRepository.findAllByTypeAndStatus(type, status, Pageable.unpaged()).getContent();
        }
        if (status != null) {
            return adjustmentRequestRepository.findAllByStatus(status, Pageable.unpaged()).getContent();
        }
        if (type != null) {
            return adjustmentRequestRepository.findAllByType(type, Pageable.unpaged()).getContent();
        }
        return adjustmentRequestRepository.findAll(Pageable.unpaged()).getContent();
    }

    private boolean matchesKeyword(AdjustmentRequestResponse response, String keyword) {
        if (response.getStudent() != null) {
            String fullName = response.getStudent().getFullName();
            String personCode = response.getStudent().getPersonCode();
            if ((fullName != null && fullName.toLowerCase().contains(keyword)) ||
                    (personCode != null && personCode.toLowerCase().contains(keyword))) {
                return true;
            }
        }

        if (response.getCurrentTopicTitle() != null && response.getCurrentTopicTitle().toLowerCase().contains(keyword)) {
            return true;
        }

        if (response.getProposedTopicTitle() != null && response.getProposedTopicTitle().toLowerCase().contains(keyword)) {
            return true;
        }

        return response.getReason() != null && response.getReason().toLowerCase().contains(keyword);
    }
}

