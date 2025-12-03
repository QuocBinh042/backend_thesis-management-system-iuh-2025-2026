package vn.fit.iuh.thesis_service.services.academic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.ExtensionStatus;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.ExtensionRule;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersionInfo;
import vn.fit.iuh.thesis_service.domain.academic.StageMeta;
import vn.fit.iuh.thesis_service.domain.academic.ThesisExtension;
import vn.fit.iuh.thesis_service.domain.academic.ThesisExtensionHistory;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.request.academic.ThesisExtensionDecisionRequest;
import vn.fit.iuh.thesis_service.dtos.request.academic.ThesisExtensionSubmitRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.ThesisExtensionHistoryResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.ThesisExtensionResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorAssignmentInfo;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ThesisExtensionRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.committee.DecisionRepository;
import vn.fit.iuh.thesis_service.domain.committee.Decision;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.UserTransformationService;
import vn.fit.iuh.thesis_service.services.EstablishmentDecisionHelper;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import net.devh.boot.grpc.client.inject.GrpcClient;
import vn.iuh.grpc.StudentServiceGrpc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ThesisExtensionServiceImpl.java
 * @date 11/10/2025 11:15 AM
 * @project Thesis Management System
 * Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ThesisExtensionServiceImpl implements ThesisExtensionService {

    private static final String HISTORY_ACTION_SUBMITTED = "SUBMITTED";
    private static final String HISTORY_ACTION_DECIDED = "DECIDED";

    private final ThesisExtensionRepository thesisExtensionRepository;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final InstructorRegistrationPeriodRepository instructorRegistrationPeriodRepository;
    private final CohortRepository cohortRepository;
    private final ProgramVersionRepository programVersionRepository;
    private final ClassGroupRepository classGroupRepository;
    private final DecisionRepository decisionRepository;
    private final EstablishmentDecisionHelper establishmentDecisionHelper;
    private final PaginationService paginationService;
    private final UserTransformationService userTransformationService;

    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClientStudentServiceBlockingStub;

    @Override
    public PaginationResponse<ThesisExtensionResponse> getExtensions(
            ExtensionStatus status,
            StageKey type,
            String cohortId,
            String majorId,
            String keyword,
            String studentId,
            int page,
            int pageSize) {

        List<ThesisExtension> extensions = fetchExtensions(status, type);

        if (cohortId != null && !cohortId.isBlank()
                && majorId != null && !majorId.isBlank()) {
            List<String> studentIds = userTransformationService.getStudentIdsByCohortAndMajor(cohortId, majorId);
            if (studentIds.isEmpty()) {
                return paginationService.paginate(Collections.emptyList(), page, pageSize);
            }

            List<ThesisExtension> filteredByStudent = extensions.stream()
                    .filter(extension -> studentIds.contains(extension.getStudentId()))
                    .collect(Collectors.toList());

            extensions = filteredByStudent;
        }

        if (studentId != null && !studentId.isBlank()) {
            String trimmedStudentId = studentId.trim();
            extensions = extensions.stream()
                    .filter(extension -> trimmedStudentId.equals(extension.getStudentId()))
                    .collect(Collectors.toList());
        }

        if (extensions.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        List<ThesisExtensionResponse> responses = extensions.stream()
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
    public ThesisExtensionResponse submit(ThesisExtensionSubmitRequest request) {
        if (request.getStudentId() == null || request.getStudentId().isBlank()) {
            throw new ConflictException("Student ID is required.");
        }

        if (request.getType() == null) {
            throw new ConflictException("Stage type is required.");
        }

        ExtensionContext context = loadExtensionContext(request.getStudentId(), request.getType());
        int maxExtensionCount = context.stageRule().getMaxExtensionCount();
        if (maxExtensionCount > 0 && context.approvedCount() >= maxExtensionCount) {
            throw new ConflictException("Học viên đã đạt số lần gia hạn tối đa cho giai đoạn này.");
        }

        ThesisExtension thesisExtension = ThesisExtension.builder()
                .studentId(request.getStudentId())
                .type(request.getType())
                .status(ExtensionStatus.PENDING)
                .reason(request.getReason())
                .documentIds(request.getDocumentIds() != null ? new ArrayList<>(request.getDocumentIds()) : new ArrayList<>())
                .histories(new ArrayList<>())
                .build();

        thesisExtension.getHistories().add(buildHistory(
                HISTORY_ACTION_SUBMITTED,
                ExtensionStatus.PENDING,
                request.getStudentId(),
                request.getReason()
        ));

        ThesisExtension savedExtension = thesisExtensionRepository.save(thesisExtension);
        return mapToResponse(savedExtension);
    }

    @Override
    public ThesisExtensionResponse decide(String extensionId, ThesisExtensionDecisionRequest request) {
        ThesisExtension thesisExtension = thesisExtensionRepository.findById(extensionId)
                .orElseThrow(() -> new ResourceNotFoundException("ThesisExtension", "id", extensionId));

        if (Objects.equals(thesisExtension.getStatus(), ExtensionStatus.APPROVED)
                || Objects.equals(thesisExtension.getStatus(), ExtensionStatus.REJECTED)) {
            throw new ConflictException("Thesis extension has already been processed.");
        }

        if (request.getStatus() == null || request.getStatus() == ExtensionStatus.PENDING) {
            throw new ConflictException("Decision status must be APPROVED or REJECTED.");
        }

        if (request.getUserId() == null || request.getUserId().isBlank()) {
            throw new ConflictException("User ID is required to process thesis extension.");
        }

        ExtensionContext context = loadExtensionContext(thesisExtension.getStudentId(), thesisExtension.getType());
        if (request.getStatus() == ExtensionStatus.APPROVED) {
            int maxExtensionCount = context.stageRule().getMaxExtensionCount();
            if (maxExtensionCount > 0 && context.approvedCount() >= maxExtensionCount) {
                throw new ConflictException("Không thể duyệt vì học viên đã đạt số lần gia hạn tối đa.");
            }

            applyExtensionToStudentRegistration(thesisExtension, context);
        }

        thesisExtension.setStatus(request.getStatus());

        List<ThesisExtensionHistory> histories = thesisExtension.getHistories();
        if (histories == null) {
            histories = new ArrayList<>();
            thesisExtension.setHistories(histories);
        }

        histories.add(buildHistory(
                HISTORY_ACTION_DECIDED,
                request.getStatus(),
                request.getUserId(),
                request.getNote()
        ));

        ThesisExtension updatedExtension = thesisExtensionRepository.save(thesisExtension);
        return mapToResponse(updatedExtension);
    }

    private void applyExtensionToStudentRegistration(ThesisExtension extension, ExtensionContext context) {
        StudentRegistration registration = context.registration();
        if (registration == null) {
            return;
        }

        List<String> extensionIds = registration.getExtensionIds();
        if (extensionIds == null) {
            extensionIds = new ArrayList<>();
            registration.setExtensionIds(extensionIds);
        }
        if (!extensionIds.contains(extension.getId())) {
            extensionIds.add(extension.getId());
        }

        EnumMap<StageKey, LocalDate> deadlines;
        if (registration.getStageDeadlines() == null) {
            deadlines = new EnumMap<>(StageKey.class);
        } else if (registration.getStageDeadlines() instanceof EnumMap) {
            deadlines = new EnumMap<>(registration.getStageDeadlines());
        } else {
            deadlines = new EnumMap<>(StageKey.class);
            deadlines.putAll(registration.getStageDeadlines());
        }

        StageKey stageKey = extension.getType();
        LocalDate currentDeadline = deadlines.get(stageKey);
        if (currentDeadline == null) {
            currentDeadline = resolveBaselineDeadline(registration, context.programVersion(), stageKey);
        }

        LocalDate newDeadline = extendDeadline(currentDeadline, context.stageRule());
        if (newDeadline != null) {
            deadlines.put(stageKey, newDeadline);
            registration.setStageDeadlines(deadlines);
        }

        studentRegistrationRepository.save(registration);
    }

    private LocalDate extendDeadline(LocalDate currentDeadline, ExtensionRule.ExtensionStageRule stageRule) {
        if (currentDeadline == null || stageRule == null) {
            return currentDeadline;
        }
        int monthsPerExtension = stageRule.getDefaultMonthsPerExtension();
        if (monthsPerExtension <= 0) {
            return currentDeadline;
        }
        return currentDeadline.plusMonths(monthsPerExtension);
    }

    private LocalDate resolveBaselineDeadline(StudentRegistration registration,
                                              ProgramVersion programVersion,
                                              StageKey stageKey) {
        if (registration == null || programVersion == null
                || registration.getAssignedDate() == null
                || programVersion.getStageMeta() == null) {
            return null;
        }

        return programVersion.getStageMeta().stream()
                .filter(meta -> meta.getStageKey() == stageKey)
                .map(StageMeta::getDuration)
                .filter(Objects::nonNull)
                .findFirst()
                .map(duration -> registration.getAssignedDate().plusDays(duration))
                .orElse(null);
    }

    private ThesisExtensionHistory buildHistory(String action,
                                                ExtensionStatus status,
                                                String actorId,
                                                String note) {
        return ThesisExtensionHistory.builder()
                .action(action)
                .status(status)
                .actorId(actorId)
                .note(note)
                .createdAt(Instant.now())
                .build();
    }

    private ThesisExtensionResponse mapToResponse(ThesisExtension thesisExtension) {
        List<ThesisExtensionHistoryResponse> historyResponses = Collections.emptyList();
        if (thesisExtension.getHistories() != null) {
            historyResponses = thesisExtension.getHistories()
                    .stream()
                    .map(history -> ThesisExtensionHistoryResponse.builder()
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
            studentInfo = userTransformationService.getStudentInfoById(thesisExtension.getStudentId());
        } catch (Exception ex) {
            log.warn("[THESIS-EXTENSION] Unable to fetch student info for id={}", thesisExtension.getStudentId(), ex);
        }

        String registrationId = null;
        String topicId = null;
        String topicTitle = null;
        String topicTitleEn = null;
        String thesisWorkDirection = null;
        List<InstructorAssignmentInfo> instructors = Collections.emptyList();

        ExtensionContext context = loadExtensionContext(thesisExtension.getStudentId(), thesisExtension.getType());
        StudentRegistration registration = context.registration();
        registrationId = registration.getId();
        thesisWorkDirection = registration.getThesisWorkDirection();

        StudentRegistrationDetailResponse registrationDetail =
                userTransformationService.buildStudentRegistrationDetailResponse(registration);

        if (registrationDetail != null) {
            topicId = registrationDetail.getTopicId();
            topicTitle = registrationDetail.getTopicTitle();
            topicTitleEn = registrationDetail.getTopicTitleEn();
            if (registrationDetail.getInstructors() != null) {
                instructors = new ArrayList<>(registrationDetail.getInstructors());
            }
        }

        List<String> documentIds = thesisExtension.getDocumentIds() != null
                ? new ArrayList<>(thesisExtension.getDocumentIds())
                : Collections.emptyList();

        LocalDate deadline = calculateDeadline(registration, context.programVersion(), thesisExtension.getType());

        return ThesisExtensionResponse.builder()
                .id(thesisExtension.getId())
                .studentId(thesisExtension.getStudentId())
                .student(studentInfo)
                .type(thesisExtension.getType())
                .status(thesisExtension.getStatus())
                .reason(thesisExtension.getReason())
                .documentIds(documentIds)
                .registrationId(registrationId)
                .topicId(topicId)
                .topicTitle(topicTitle)
                .topicTitleEn(topicTitleEn)
                .thesisWorkDirection(thesisWorkDirection)
                .instructors(instructors)
                .histories(historyResponses)
                .deadline(deadline)
                .build();
    }

    private LocalDate calculateDeadline(StudentRegistration registration, ProgramVersion programVersion, StageKey stageKey) {
        if (registration == null || programVersion == null || programVersion.getStageMeta() == null) {
            return null;
        }

        LocalDate decisionDateTemp = null;
        
        if (registration.getDecisionId() != null && !registration.getDecisionId().isEmpty()) {
            Optional<Decision> decisionOpt = decisionRepository.findById(registration.getDecisionId());
            if (decisionOpt.isPresent()) {
                decisionDateTemp = decisionOpt.get().getDecisionDate();
                log.debug("[CALCULATE-DEADLINE] Using decisionDate from decision: {} for registration {}", 
                        decisionDateTemp, registration.getId());
            }
        }
        
        if (decisionDateTemp == null && registration.getRegistrationPeriodId() != null) {
            decisionDateTemp = establishmentDecisionHelper.getEstablishmentDecisionDate(registration.getRegistrationPeriodId());
            log.debug("[CALCULATE-DEADLINE] Using decisionDate from establishment decision: {} for registration {}", 
                    decisionDateTemp, registration.getId());
        }
        
        final LocalDate decisionDate = decisionDateTemp;
        
        if (decisionDate == null) {
            log.warn("[CALCULATE-DEADLINE] No decisionDate found for registration {}", registration.getId());
            return null;
        }

        return programVersion.getStageMeta().stream()
                .filter(meta -> meta.getStageKey() == stageKey)
                .map(StageMeta::getDuration)
                .filter(Objects::nonNull)
                .findFirst()
                .map(duration -> decisionDate.plusDays(duration))
                .orElse(null);
    }

    private ExtensionContext loadExtensionContext(String studentId, StageKey stageKey) {
        StudentRegistration registration = studentRegistrationRepository
                .findTopByStudentIdOrderByAssignedDateDesc(studentId)
                .orElseThrow(() -> new ConflictException("Không tìm thấy đăng ký hiện tại của học viên để xử lý gia hạn."));

        ProgramVersion programVersion = resolveProgramVersion(registration)
                .orElseThrow(() -> new ConflictException("Không tìm thấy cấu hình chương trình cho học viên."));

        if (programVersion.getReviewPolicy() == null
                || programVersion.getReviewPolicy().getExtension() == null) {
            throw new ConflictException("Chương trình chưa cấu hình chính sách gia hạn.");
        }

        ExtensionRule.ExtensionStageRule stageRule = programVersion.getReviewPolicy()
                .getExtension()
                .getExtensionStageRule(stageKey);

        if (stageRule == null) {
            throw new ConflictException("Chương trình chưa cấu hình chính sách gia hạn cho giai đoạn " + stageKey);
        }

        long approvedCount = thesisExtensionRepository.countByStudentIdAndTypeAndStatus(
                studentId,
                stageKey,
                ExtensionStatus.APPROVED
        );

        return new ExtensionContext(registration, programVersion, stageRule, approvedCount);
    }

    private Optional<ProgramVersion> resolveProgramVersion(StudentRegistration registration) {
        String studentId = registration.getStudentId();
        log.info("[RESOLVE-PROGRAM-VERSION] Resolving program version for registrationId={}, studentId={}", 
                registration.getId(), studentId);
        
        FetcherUserByIdResponse student = null;
        try {
            student = userGrpcClientStudentServiceBlockingStub
                    .fetcherUserById(FetcherUserByIdRequest.newBuilder().setId(studentId).build());
        } catch (Exception e) {
            log.error("[RESOLVE-PROGRAM-VERSION] Error fetching student info, studentId={}, error={}", studentId, e.getMessage());
            return Optional.empty();
        }
        
        if (student == null) {
            log.warn("[RESOLVE-PROGRAM-VERSION] Student not found, studentId={}", studentId);
            return Optional.empty();
        }
        
        String cohortId = student.getCohortId();
        if (cohortId == null || cohortId.isBlank()) {
            log.warn("[RESOLVE-PROGRAM-VERSION] Student missing cohortId, studentId={}", studentId);
            return Optional.empty();
        }
        
        Cohort cohort = cohortRepository.findById(cohortId).orElse(null);
        if (cohort == null) {
            log.warn("[RESOLVE-PROGRAM-VERSION] Cohort not found, cohortId={}", cohortId);
            return Optional.empty();
        }
        
        if (cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
            log.warn("[RESOLVE-PROGRAM-VERSION] Cohort missing ProgramVersionInfo, cohortId={}", cohortId);
            return Optional.empty();
        }

        MasterTrack studentMasterTrack = null;
        if (student.getClassGroupId() != null && !student.getClassGroupId().isBlank()) {
            String classGroupId = student.getClassGroupId();
            ClassGroup classGroup = classGroupRepository.findById(classGroupId).orElse(null);
            if (classGroup != null) {
                studentMasterTrack = classGroup.getMasterTrack();
                log.info("[RESOLVE-PROGRAM-VERSION] Found masterTrack from ClassGroup, classGroupId={}, masterTrack={}", 
                        classGroupId, studentMasterTrack);
            } else {
                log.warn("[RESOLVE-PROGRAM-VERSION] ClassGroup not found, classGroupId={}", classGroupId);
            }
        } else {
            log.warn("[RESOLVE-PROGRAM-VERSION] Student missing classGroupId, studentId={}", studentId);
        }

        List<ProgramVersionInfo> infos = cohort.getProgramVersionInfo();
        log.info("[RESOLVE-PROGRAM-VERSION] Found {} ProgramVersionInfo entries, studentMasterTrack={}", 
                infos.size(), studentMasterTrack);
        
        for (ProgramVersionInfo info : infos) {
            if (info.getProgramVersionId() == null || info.getProgramVersionId().isBlank()) {
                log.debug("[RESOLVE-PROGRAM-VERSION] Skipping ProgramVersionInfo with null/blank programVersionId");
                continue;
            }
            Optional<ProgramVersion> programVersionOpt = programVersionRepository.findById(info.getProgramVersionId());
            if (programVersionOpt.isEmpty()) {
                log.warn("[RESOLVE-PROGRAM-VERSION] ProgramVersion not found, programVersionId={}", info.getProgramVersionId());
                continue;
            }
            ProgramVersion programVersion = programVersionOpt.get();
            log.debug("[RESOLVE-PROGRAM-VERSION] Checking ProgramVersion, id={}, track={}, studentTrack={}", 
                    programVersion.getId(), programVersion.getTrack(), studentMasterTrack);
            
            if (studentMasterTrack == null
                    || programVersion.getTrack() == null
                    || programVersion.getTrack() == studentMasterTrack) {
                log.info("[RESOLVE-PROGRAM-VERSION] Found matching ProgramVersion, id={}, track={}", 
                        programVersion.getId(), programVersion.getTrack());
                return Optional.of(programVersion);
            }
        }

        log.info("[RESOLVE-PROGRAM-VERSION] No matching ProgramVersion found, using fallback");
        ProgramVersionInfo fallback = infos.get(0);
        if (fallback.getProgramVersionId() == null || fallback.getProgramVersionId().isBlank()) {
            log.warn("[RESOLVE-PROGRAM-VERSION] Fallback ProgramVersionInfo has null/blank programVersionId");
            return Optional.empty();
        }

        Optional<ProgramVersion> fallbackVersion = programVersionRepository.findById(fallback.getProgramVersionId());
        if (fallbackVersion.isPresent()) {
            log.info("[RESOLVE-PROGRAM-VERSION] Using fallback ProgramVersion, id={}", fallback.getProgramVersionId());
        } else {
            log.warn("[RESOLVE-PROGRAM-VERSION] Fallback ProgramVersion not found, programVersionId={}", fallback.getProgramVersionId());
        }
        return fallbackVersion;
    }

    private List<ThesisExtension> fetchExtensions(ExtensionStatus status, StageKey type) {
        if (status != null && type != null) {
            return thesisExtensionRepository.findAllByTypeAndStatus(type, status, Pageable.unpaged()).getContent();
        }
        if (status != null) {
            return thesisExtensionRepository.findAllByStatus(status, Pageable.unpaged()).getContent();
        }
        if (type != null) {
            return thesisExtensionRepository.findAllByType(type, Pageable.unpaged()).getContent();
        }
        return thesisExtensionRepository.findAll(Pageable.unpaged()).getContent();
    }

    private boolean matchesKeyword(ThesisExtensionResponse response, String keyword) {
        if (response.getStudent() != null) {
            String fullName = response.getStudent().getFullName();
            String personCode = response.getStudent().getPersonCode();
            if ((fullName != null && fullName.toLowerCase().contains(keyword)) ||
                    (personCode != null && personCode.toLowerCase().contains(keyword))) {
                return true;
            }
        }

        if (response.getTopicTitle() != null && response.getTopicTitle().toLowerCase().contains(keyword)) {
            return true;
        }

        return response.getTopicTitleEn() != null
                && response.getTopicTitleEn().toLowerCase().contains(keyword);
    }

    private record ExtensionContext(
            StudentRegistration registration,
            ProgramVersion programVersion,
            ExtensionRule.ExtensionStageRule stageRule,
            long approvedCount
    ) {
    }
}

