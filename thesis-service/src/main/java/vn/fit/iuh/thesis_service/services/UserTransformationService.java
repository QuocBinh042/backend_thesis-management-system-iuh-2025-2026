package vn.fit.iuh.thesis_service.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersionInfo;
import vn.fit.iuh.thesis_service.domain.academic.StageMeta;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
import vn.fit.iuh.thesis_service.domain.committee.Decision;
import vn.fit.iuh.thesis_service.domain.registration.InstructorAssignment;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.services.academic.AcademicHistoryService;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicHistoryResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorDetailAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentApprovalDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentAssignTopicInstructorResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentInstructorApprovalResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentTimelineOverviewResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentTopicApprovalResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentWithAssignmentsResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorAssignmentInfo;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorStudentResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorAssignmentRepository;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.GetStudentsByCohortAndMajorRequest;
import vn.iuh.grpc.GetStudentsByCohortAndMajorResponse;
import vn.iuh.grpc.StudentServiceGrpc;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserTransformationService {
    private final ClassGroupRepository classGroupRepository;
    private final TopicRepository topicRepository;
    private final InstructorAssignmentRepository instructorAssignmentRepository;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final CohortRepository cohortRepository;
    private final ProgramVersionRepository programVersionRepository;
    private final AcademicHistoryService academicHistoryService;
    private final vn.fit.iuh.thesis_service.repositories.committee.DecisionRepository decisionRepository;
    private final EstablishmentDecisionHelper establishmentDecisionHelper;

    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClientStudentServiceBlockingStub;

    private String resolveClassGroupCode(String classGroupId) {
        return classGroupRepository.findById(classGroupId)
                .map(ClassGroup::getCode)
                .orElse("Chưa cập nhật");
    }

    private FetcherUserByIdResponse fetchUserById(String userId) {
        try {
            return userGrpcClientStudentServiceBlockingStub
                    .fetcherUserById(FetcherUserByIdRequest.newBuilder().setId(userId).build());
        } catch (Exception e) {
            log.warn("Failed to fetch user for userId={}", userId);
            return null;
        }
    }

    public boolean userHasRole(String userId, String roleName) {
        FetcherUserByIdResponse user = fetchUserById(userId);
        if (user == null || user.getRolesList() == null || user.getRolesList().isEmpty()) {
            return false;
        }
        return user.getRolesList().stream()
                .anyMatch(role -> role != null && role.equalsIgnoreCase(roleName));
    }

    public StudentInfoResponse buildStudentInfo(FetcherUserByIdResponse student) {
        return StudentInfoResponse.builder()
                .id(student.getId())
                .personCode(student.getUsername())
                .fullName(student.getFullName())
                .dateOfBirth(student.getDateOfBirth())
                .classGroup(resolveClassGroupCode(student.getClassGroupId()))
                .gender(student.getGender())
                .email(student.getEmail())
                .build();
    }

    public StudentInfoResponse getStudentInfoById(String studentId) {
        FetcherUserByIdResponse student = fetchUserById(studentId);
        return student != null ? buildStudentInfo(student) : null;
    }

    public String getStudentMajorId(String studentId) {
        FetcherUserByIdResponse student = fetchUserById(studentId);
        return student != null ? student.getMajorId() : null;
    }

    public InstructorInfoResponse buildInstructorInfo(FetcherUserByIdResponse instructor) {
        return InstructorInfoResponse.builder()
                .id(instructor.getId())
                .personCode(instructor.getUsername())
                .fullName(instructor.getFullName())
                .email(instructor.getEmail())
                .phoneNumber(instructor.getPhoneNumber())
                .organization(instructor.getOrganization())
                .position(instructor.getPosition())
                .isInternal(instructor.getIsInternal())
                .isApproved(instructor.getIsApproved())
                .degrees(instructor.getDegreesList())
                .masterStudentCount(instructor.getMasterStudentCount())
                .doctoralStudentCount(instructor.getDoctoralStudentCount())
                .thesisWorkDirection(instructor.getThesisWorkDirection())
                .build();
    }

    public InstructorInfoResponse getInstructorInfoById(String instructorId) {
        FetcherUserByIdResponse instructor = fetchUserById(instructorId);
        return instructor != null ? buildInstructorInfo(instructor) : null;
    }

    public InstructorInfoResponse getInstructorInfoByIdWithSnapshot(String instructorId, LocalDate effectiveDate) {
        FetcherUserByIdResponse instructor = fetchUserById(instructorId);
        if (instructor == null) {
            return null;
        }

        if (effectiveDate == null) {
            return buildInstructorInfo(instructor);
        }

        AcademicHistoryResponse historySnapshot = academicHistoryService
                .getAcademicHistoriesSnapshot(instructorId, effectiveDate);

        if (historySnapshot == null) {
            return buildInstructorInfo(instructor);
        }

        List<String> degreeStrings = null;
        if (historySnapshot.getDegrees() != null && !historySnapshot.getDegrees().isEmpty()) {
            degreeStrings = historySnapshot.getDegrees().stream()
                    .map(AcademicDegree::name)
                    .collect(Collectors.toList());
        }

        return InstructorInfoResponse.builder()
                .id(instructor.getId())
                .personCode(instructor.getUsername())
                .fullName(instructor.getFullName())
                .email(instructor.getEmail())
                .phoneNumber(instructor.getPhoneNumber())
                .organization(historySnapshot.getOrganization() != null ? historySnapshot.getOrganization()
                        : instructor.getOrganization())
                .position(historySnapshot.getPosition() != null ? historySnapshot.getPosition()
                        : instructor.getPosition())
                .isInternal(instructor.getIsInternal())
                .isApproved(instructor.getIsApproved())
                .degrees(degreeStrings != null ? degreeStrings : instructor.getDegreesList())
                .masterStudentCount(instructor.getMasterStudentCount())
                .doctoralStudentCount(instructor.getDoctoralStudentCount())
                .thesisWorkDirection(instructor.getThesisWorkDirection())
                .build();
    }

    private List<InstructorAssignment> getValidAssignments(List<String> assignmentIds) {
        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return Collections.emptyList();
        }
        return instructorAssignmentRepository.findAllById(assignmentIds).stream()
                .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                        && a.getStatus() != AssignmentStatus.REJECTED)
                .collect(Collectors.toList());
    }

    private <T> List<T> mapAssignmentsToResponse(List<InstructorAssignment> assignments,
            LocalDate decisionDate,
            Function<InstructorAssignment, InstructorInfoResponse> instructorFetcher,
            Function<InstructorAssignmentContext, T> mapper) {
        return assignments.stream()
                .map(assignment -> {
                    try {
                        InstructorInfoResponse instructorInfo = instructorFetcher.apply(assignment);
                        if (instructorInfo == null) {
                            log.warn("Instructor info not found for assignmentId={}, instructorId={}",
                                    assignment.getId(), assignment.getInstructorId());
                            return null;
                        }
                        return mapper.apply(new InstructorAssignmentContext(assignment, instructorInfo));
                    } catch (Exception e) {
                        log.error("Error processing assignment id={}, error={}", assignment.getId(), e.getMessage(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private TopicInfo extractTopicInfo(String topicId) {
        if (topicId == null) {
            return new TopicInfo(null, null);
        }
        return topicRepository.findById(topicId)
                .map(topic -> new TopicInfo(topic.getTitle(), topic.getTitleEn()))
                .orElse(new TopicInfo(null, null));
    }

    private TopicResponse buildTopicResponse(String topicId) {
        if (topicId == null) {
            return null;
        }
        return topicRepository.findById(topicId)
                .map(topic -> TopicResponse.builder()
                        .id(topic.getId())
                        .title(topic.getTitle())
                        .titleEn(topic.getTitleEn())
                        .status(topic.getStatus())
                        .histories(topic.getHistories())
                        .build())
                .orElse(null);
    }

    public StudentRegistrationDetailResponse buildStudentRegistrationDetailResponse(StudentRegistration registration,
            LocalDate providedDecisionDate) {
        try {
            StudentInfoResponse studentInfo = getStudentInfoById(registration.getStudentId());
            if (studentInfo == null) {
                log.warn("[BUILD-REGISTRATION-DETAIL] Student info not found for studentId={}",
                        registration.getStudentId());
                return null;
            }

            TopicInfo topicInfo = extractTopicInfo(registration.getTopicId());
            LocalDate decisionDate = providedDecisionDate != null
                    ? providedDecisionDate
                    : establishmentDecisionHelper.getEstablishmentDecisionDate(registration.getRegistrationPeriodId());

            List<InstructorAssignment> validAssignments = getValidAssignments(
                    registration.getInstructorAssignmentIds());

            List<InstructorAssignmentInfo> instructors = mapAssignmentsToResponse(
                    validAssignments,
                    decisionDate,
                    assignment -> decisionDate != null
                            ? getInstructorInfoByIdWithSnapshot(assignment.getInstructorId(), decisionDate)
                            : getInstructorInfoById(assignment.getInstructorId()),
                    ctx -> InstructorAssignmentInfo.builder()
                            .instructorName(ctx.instructorInfo.getFullName())
                            .mode(ctx.assignment.getMode() != null ? ctx.assignment.getMode().toString() : null)
                            .degrees(ctx.instructorInfo.getDegrees() != null ? ctx.instructorInfo.getDegrees()
                                    : new ArrayList<>())
                            .organization(ctx.instructorInfo.getOrganization())
                            .build());

            return StudentRegistrationDetailResponse.builder()
                    .id(registration.getId())
                    .studentId(registration.getStudentId())
                    .personCode(studentInfo.getPersonCode())
                    .fullName(studentInfo.getFullName())
                    .dateOfBirth(studentInfo.getDateOfBirth())
                    .classGroup(studentInfo.getClassGroup())
                    .gender(studentInfo.getGender())
                    .email(studentInfo.getEmail())
                    .registrationPeriodId(registration.getRegistrationPeriodId())
                    .topicId(registration.getTopicId())
                    .topicTitle(topicInfo.title)
                    .topicTitleEn(topicInfo.titleEn)
                    .instructors(instructors)
                    .assignedDate(registration.getAssignedDate())
                    .endedDate(registration.getEndedDate())
                    .status(registration.getStatus())
                    .build();
        } catch (Exception e) {
            log.error("[BUILD-REGISTRATION-DETAIL] Error building registration detail for id={}, error={}",
                    registration.getId(), e.getMessage(), e);
            return null;
        }
    }

    public StudentRegistrationDetailResponse buildStudentRegistrationDetailResponse(StudentRegistration registration) {
        return buildStudentRegistrationDetailResponse(registration, null);
    }

    public StudentRegistrationInstructorDetailResponse buildStudentRegistrationResponse(
            StudentRegistration studentRegistration) {
        StudentInfoResponse studentInfo = getStudentInfoById(studentRegistration.getStudentId());
        
        LocalDate decisionDateTemp = null;
        if (studentRegistration.getDecisionId() != null && !studentRegistration.getDecisionId().isEmpty()) {
            try {
                Optional<Decision> decisionOpt =
                        decisionRepository.findById(studentRegistration.getDecisionId());
                if (decisionOpt.isPresent()) {
                    decisionDateTemp = decisionOpt.get().getDecisionDate();
                    log.debug("[BUILD-REGISTRATION-RESPONSE] Using decisionDate from RESULT decision: {} for student {}",
                            decisionDateTemp, studentRegistration.getStudentId());
                }
            } catch (Exception e) {
                log.warn("[BUILD-REGISTRATION-RESPONSE] Error fetching decision {}: {}, falling back to establishment decision",
                        studentRegistration.getDecisionId(), e.getMessage());
            }
        }
        
        if (decisionDateTemp == null) {
            decisionDateTemp = establishmentDecisionHelper
                    .getEstablishmentDecisionDate(studentRegistration.getRegistrationPeriodId());
            log.debug("[BUILD-REGISTRATION-RESPONSE] Using decisionDate from ESTABLISHMENT decision: {} for student {}",
                    decisionDateTemp, studentRegistration.getStudentId());
        }
        
        final LocalDate decisionDate = decisionDateTemp;

        List<InstructorAssignment> validAssignments = getValidAssignments(
                studentRegistration.getInstructorAssignmentIds());

        List<InstructorDetailAssignmentResponse> instructorDetailAssignments = mapAssignmentsToResponse(
                validAssignments,
                decisionDate,
                assignment -> decisionDate != null
                        ? getInstructorInfoByIdWithSnapshot(assignment.getInstructorId(), decisionDate)
                        : getInstructorInfoById(assignment.getInstructorId()),
                ctx -> InstructorDetailAssignmentResponse.builder()
                        .instructor(ctx.instructorInfo)
                        .mode(ctx.assignment.getMode())
                        .status(ctx.assignment.getStatus())
                        .build());

        TopicResponse topicInfo = buildTopicResponse(studentRegistration.getTopicId());

        return StudentRegistrationInstructorDetailResponse.builder()
                .id(studentRegistration.getId())
                .registrationId(studentRegistration.getRegistrationPeriodId())
                .student(studentInfo)
                .instructorDetailAssignments(instructorDetailAssignments)
                .topic(topicInfo)
                .thesisWorkDirection(studentRegistration.getThesisWorkDirection())
                .assignedDate(studentRegistration.getAssignedDate())
                .endedDate(studentRegistration.getEndedDate())
                .status(studentRegistration.getStatus())
                .build();
    }

    public StudentRegistrationInstructorDetailResponse buildStudentRegistrationResponseWithFullHistory(
            StudentRegistration studentRegistration) {
        StudentInfoResponse studentInfo = getStudentInfoById(studentRegistration.getStudentId());
        
        // Try to get decisionDate from RESULT decision first (if decisionId exists)
        LocalDate decisionDateTemp = null;
        if (studentRegistration.getDecisionId() != null && !studentRegistration.getDecisionId().isEmpty()) {
            try {
                Optional<vn.fit.iuh.thesis_service.domain.committee.Decision> decisionOpt = 
                        decisionRepository.findById(studentRegistration.getDecisionId());
                if (decisionOpt.isPresent()) {
                    decisionDateTemp = decisionOpt.get().getDecisionDate();
                    log.debug("[BUILD-REGISTRATION-RESPONSE-FULL] Using decisionDate from RESULT decision: {} for student {}",
                            decisionDateTemp, studentRegistration.getStudentId());
                }
            } catch (Exception e) {
                log.warn("[BUILD-REGISTRATION-RESPONSE-FULL] Error fetching decision {}: {}, falling back to establishment decision",
                        studentRegistration.getDecisionId(), e.getMessage());
            }
        }
        
        // Fallback to establishment decision date if no RESULT decision found
        if (decisionDateTemp == null) {
            decisionDateTemp = establishmentDecisionHelper
                    .getEstablishmentDecisionDate(studentRegistration.getRegistrationPeriodId());
            log.debug("[BUILD-REGISTRATION-RESPONSE-FULL] Using decisionDate from ESTABLISHMENT decision: {} for student {}",
                    decisionDateTemp, studentRegistration.getStudentId());
        }
        
        final LocalDate decisionDate = decisionDateTemp;

        List<String> assignmentIds = studentRegistration.getInstructorAssignmentIds();
        List<InstructorAssignment> allAssignments = (assignmentIds == null || assignmentIds.isEmpty())
                ? Collections.emptyList()
                : instructorAssignmentRepository.findAllById(assignmentIds);

        List<InstructorDetailAssignmentResponse> instructorDetailAssignments = mapAssignmentsToResponse(
                allAssignments,
                decisionDate,
                assignment -> decisionDate != null
                        ? getInstructorInfoByIdWithSnapshot(assignment.getInstructorId(), decisionDate)
                        : getInstructorInfoById(assignment.getInstructorId()),
                ctx -> InstructorDetailAssignmentResponse.builder()
                        .instructor(ctx.instructorInfo)
                        .mode(ctx.assignment.getMode())
                        .status(ctx.assignment.getStatus())
                        .histories(ctx.assignment.getHistories())
                        .build());

        TopicResponse topicInfo = buildTopicResponse(studentRegistration.getTopicId());

        return StudentRegistrationInstructorDetailResponse.builder()
                .id(studentRegistration.getId())
                .registrationId(studentRegistration.getRegistrationPeriodId())
                .student(studentInfo)
                .instructorDetailAssignments(instructorDetailAssignments)
                .topic(topicInfo)
                .thesisWorkDirection(studentRegistration.getThesisWorkDirection())
                .assignedDate(studentRegistration.getAssignedDate())
                .endedDate(studentRegistration.getEndedDate())
                .status(studentRegistration.getStatus())
                .build();
    }

    public StudentTimelineOverviewResponse buildStudentTimelineOverviewResponse(
            StudentRegistration studentRegistration) {
        if (studentRegistration == null) {
            log.warn("[BUILD-TIMELINE-OVERVIEW] Registration is null");
            return null;
        }

        StudentRegistrationInstructorDetailResponse detail =
                buildStudentRegistrationResponseWithFullHistory(studentRegistration);

        if (detail == null) {
            log.warn("[BUILD-TIMELINE-OVERVIEW] Unable to build detail for studentId={}",
                    studentRegistration.getStudentId());
            return null;
        }

        FetcherUserByIdResponse studentUser = fetchUserById(studentRegistration.getStudentId());
        String masterTrack = studentUser != null ? studentUser.getMasterTrack() : null;

        ProgramVersion programVersion = resolveProgramVersionForStudent(
                studentUser != null ? studentUser.getCohortId() : null,
                masterTrack);

        List<StudentTimelineOverviewResponse.StageTimelineInfo> stages = new ArrayList<>();
        if (programVersion != null && programVersion.getStageMeta() != null) {
            int order = 1;
            for (StageMeta meta : programVersion.getStageMeta()) {
                stages.add(StudentTimelineOverviewResponse.StageTimelineInfo.builder()
                        .stageKey(meta.getStageKey())
                        .label(meta.getLabel())
                        .duration(meta.getDuration())
                        .order(order++)
                        .build());
            }
        }

        Map<StageKey, LocalDate> stageDeadlines = Collections.emptyMap();
        if (studentRegistration.getStageDeadlines() != null
                && !studentRegistration.getStageDeadlines().isEmpty()) {
            stageDeadlines = new EnumMap<>(StageKey.class);
            stageDeadlines.putAll(studentRegistration.getStageDeadlines());
        }

        List<String> extensionIds = studentRegistration.getExtensionIds() != null
                ? new ArrayList<>(studentRegistration.getExtensionIds())
                : Collections.emptyList();

        return StudentTimelineOverviewResponse.builder()
                .studentId(studentRegistration.getStudentId())
                .registrationId(studentRegistration.getId())
                .registrationDetail(detail)
                .stages(stages)
                .stageDeadlines(stageDeadlines)
                .extensionIds(extensionIds)
                .programVersionId(programVersion != null ? programVersion.getId() : null)
                .build();
    }


    public List<String> getStudentIdsByCohortAndMajor(String cohortId, String majorId) {
        log.info("[GET-STUDENT-IDS] Fetching students for cohortId={}, majorId={}", cohortId, majorId);

        try {
            GetStudentsByCohortAndMajorRequest request = GetStudentsByCohortAndMajorRequest.newBuilder()
                    .setCohortId(cohortId)
                    .setMajorId(majorId)
                    .build();

            GetStudentsByCohortAndMajorResponse response = userGrpcClientStudentServiceBlockingStub
                    .getStudentsByCohortAndMajor(request);

            List<String> studentIds = response.getStudentIdsList();
            log.info("[GET-STUDENT-IDS] Found {} students for cohortId={}, majorId={}", studentIds.size(), cohortId,
                    majorId);
            return studentIds;
        } catch (Exception e) {
            log.error("[GET-STUDENT-IDS] Failed to fetch students, cohortId={}, majorId={}, error={}", cohortId,
                    majorId, e.getMessage());
            return Collections.emptyList();
        }
    }

    public StudentWithAssignmentsResponse buildStudentWithAssignmentsOnly(String studentId) {
        log.debug("[BUILD-STUDENT-WITH-ASSIGNMENTS] Building response for studentId={}", studentId);

        StudentInfoResponse studentInfo = getStudentInfoById(studentId);
        if (studentInfo == null) {
            log.warn("[BUILD-STUDENT-WITH-ASSIGNMENTS] Student info not found for studentId={}", studentId);
            return null;
        }

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
        String thesisWorkDirection = null;
        if (!registrations.isEmpty()) {
            thesisWorkDirection = registrations.get(0).getThesisWorkDirection();
        }

        List<InstructorAssignment> allAssignments = instructorAssignmentRepository.findByStudentId(studentId);
        
        List<InstructorAssignment> validAssignments = allAssignments.stream()
                .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                        && a.getStatus() != AssignmentStatus.REJECTED)
                .collect(Collectors.toList());

        List<InstructorDetailAssignmentResponse> instructorDetailAssignments = validAssignments.stream()
                .map(assignment -> {
                    InstructorInfoResponse instructor = getInstructorInfoById(assignment.getInstructorId());
                    if (instructor == null) {
                        return null;
                    }
                    return InstructorDetailAssignmentResponse.builder()
                            .instructor(instructor)
                            .mode(assignment.getMode())
                            .status(assignment.getStatus())
                            .histories(assignment.getHistories())
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return StudentWithAssignmentsResponse.builder()
                .id(studentId)
                .student(studentInfo)
                .instructorDetailAssignments(instructorDetailAssignments)
                .thesisWorkDirection(thesisWorkDirection)
                .build();
    }

    public StudentApprovalDetailResponse buildStudentApprovalDetailResponse(StudentRegistration registration) {
        try {
            StudentInfoResponse studentInfo = getStudentInfoById(registration.getStudentId());
            if (studentInfo == null) {
                log.warn("[BUILD-APPROVAL-DETAIL] Student info not found for studentId={}",
                        registration.getStudentId());
                return null;
            }

            TopicInfo topicInfo = extractTopicInfo(registration.getTopicId());
            LocalDate decisionDate = establishmentDecisionHelper
                    .getEstablishmentDecisionDate(registration.getRegistrationPeriodId());

            List<InstructorAssignment> validAssignments = getValidAssignments(
                    registration.getInstructorAssignmentIds());

            List<StudentApprovalDetailResponse.InstructorBasicInfo> instructors = mapAssignmentsToResponse(
                    validAssignments,
                    decisionDate,
                    assignment -> decisionDate != null
                            ? getInstructorInfoByIdWithSnapshot(assignment.getInstructorId(), decisionDate)
                            : getInstructorInfoById(assignment.getInstructorId()),
                    ctx -> StudentApprovalDetailResponse.InstructorBasicInfo.builder()
                            .instructorName(ctx.instructorInfo.getFullName())
                            .mode(ctx.assignment.getMode() != null ? ctx.assignment.getMode().toString() : null)
                            .degrees(ctx.instructorInfo.getDegrees() != null ? ctx.instructorInfo.getDegrees()
                                    : new ArrayList<>())
                            .build());

            return StudentApprovalDetailResponse.builder()
                    .id(registration.getId())
                    .studentId(registration.getStudentId())
                    .personCode(studentInfo.getPersonCode())
                    .fullName(studentInfo.getFullName())
                    .dateOfBirth(studentInfo.getDateOfBirth())
                    .classGroup(studentInfo.getClassGroup())
                    .gender(studentInfo.getGender())
                    .email(studentInfo.getEmail())
                    .topicTitle(topicInfo.title)
                    .topicTitleEn(topicInfo.titleEn)
                    .instructors(instructors)
                    .build();
        } catch (Exception e) {
            log.error("[BUILD-APPROVAL-DETAIL] Error building approval detail for id={}, error={}",
                    registration.getId(), e.getMessage(), e);
            return null;
        }
    }

    public StudentInstructorApprovalResponse buildStudentInstructorApprovalResponse(String studentId) {
        try {
            StudentInfoResponse studentInfo = getStudentInfoById(studentId);
            if (studentInfo == null) {
                log.warn("[BUILD-INSTRUCTOR-APPROVAL] Student info not found for studentId={}", studentId);
                return null;
            }

            List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
            String thesisWorkDirection = null;
            if (!registrations.isEmpty()) {
                thesisWorkDirection = registrations.get(0).getThesisWorkDirection();
            }

            List<InstructorAssignment> assignments = instructorAssignmentRepository.findByStudentId(studentId);

            List<StudentInstructorApprovalResponse.InstructorApprovalAssignment> instructorDetailAssignments = assignments
                    .stream()
                    .map(assignment -> {
                        try {
                            FetcherUserByIdResponse instructorUser = fetchUserById(assignment.getInstructorId());
                            if (instructorUser == null) {
                                return null;
                            }

                            StudentInstructorApprovalResponse.InstructorBasicInfo basicInfo = StudentInstructorApprovalResponse.InstructorBasicInfo
                                    .builder()
                                    .id(instructorUser.getId())
                                    .fullName(instructorUser.getFullName())
                                    .email(instructorUser.getEmail())
                                    .phoneNumber(instructorUser.getPhoneNumber())
                                    .organization(instructorUser.getOrganization())
                                    .degrees(instructorUser.getDegreesList())
                                    .masterStudentCount(instructorUser.getMasterStudentCount())
                                    .doctoralStudentCount(instructorUser.getDoctoralStudentCount())
                                    .thesisWorkDirection(instructorUser.getThesisWorkDirection())
                                    .build();

                            return StudentInstructorApprovalResponse.InstructorApprovalAssignment.builder()
                                    .instructor(basicInfo)
                                    .mode(assignment.getMode())
                                    .status(assignment.getStatus())
                                    .histories(assignment.getHistories())
                                    .build();
                        } catch (Exception e) {
                            log.error("[BUILD-INSTRUCTOR-APPROVAL] Error processing assignment id={}, error={}",
                                    assignment.getId(), e.getMessage(), e);
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            return StudentInstructorApprovalResponse.builder()
                    .id(studentId)
                    .registrationId(studentId)
                    .student(studentInfo)
                    .instructorDetailAssignments(instructorDetailAssignments)
                    .thesisWorkDirection(thesisWorkDirection)
                    .build();
        } catch (Exception e) {
            log.error("[BUILD-INSTRUCTOR-APPROVAL] Error building instructor approval for studentId={}, error={}",
                    studentId, e.getMessage(), e);
            return null;
        }
    }

    public StudentTopicApprovalResponse buildStudentTopicApprovalResponse(StudentRegistration registration) {
        if (registration == null) {
            log.warn("[BUILD-TOPIC-APPROVAL] Registration is null");
            return null;
        }

        String studentId = registration.getStudentId();
        log.debug("[BUILD-TOPIC-APPROVAL] Building response for studentId={}", studentId);

        FetcherUserByIdResponse studentUser = fetchUserById(studentId);
        if (studentUser == null) {
            log.warn("[BUILD-TOPIC-APPROVAL] Student not found for studentId={}", studentId);
            return null;
        }

        StudentInfoResponse studentInfo = StudentInfoResponse.builder()
                .id(studentUser.getId())
                .personCode(studentUser.getUsername())
                .fullName(studentUser.getFullName())
                .email(studentUser.getEmail())
                .dateOfBirth(studentUser.getDateOfBirth())
                .gender(studentUser.getGender())
                .classGroup(resolveClassGroupCode(studentUser.getClassGroupId()))
                .build();

        List<InstructorAssignment> assignments = instructorAssignmentRepository.findByStudentId(studentId);
        List<InstructorAssignment> validAssignments = assignments.stream()
                .filter(a -> a.getStatus() != AssignmentStatus.REPLACED && a.getStatus() != AssignmentStatus.REJECTED)
                .collect(Collectors.toList());

        List<StudentTopicApprovalResponse.InstructorBasicTopicInfo> instructorInfos = validAssignments.stream()
                .map(assignment -> {
                    try {
                        FetcherUserByIdResponse instructorUser = fetchUserById(assignment.getInstructorId());
                        if (instructorUser == null) {
                            return null;
                        }

                        return StudentTopicApprovalResponse.InstructorBasicTopicInfo.builder()
                                .fullName(instructorUser.getFullName())
                                .degrees(instructorUser.getDegreesList())
                                .mode(assignment.getMode())
                                .thesisWorkDirection(instructorUser.getThesisWorkDirection())
                                .build();
                    } catch (Exception e) {
                        log.error("[BUILD-TOPIC-APPROVAL] Error fetching instructor={}", assignment.getInstructorId(),
                                e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        TopicResponse topicResponse = buildTopicResponse(registration.getTopicId());

        return StudentTopicApprovalResponse.builder()
                .id(studentId)
                .registrationId(registration.getId())
                .student(studentInfo)
                .instructors(instructorInfos)
                .topic(topicResponse)
                .thesisWorkDirection(registration.getThesisWorkDirection())
                .build();
    }

    public StudentAssignTopicInstructorResponse buildStudentAssignTopicInstructorResponse(
            StudentRegistration registration) {
        if (registration == null) {
            log.warn("[BUILD-ASSIGN-TOPIC-INSTRUCTOR] Registration is null");
            return null;
        }

        String studentId = registration.getStudentId();
        log.debug("[BUILD-ASSIGN-TOPIC-INSTRUCTOR] Building response for studentId={}", studentId);

        FetcherUserByIdResponse studentUser = fetchUserById(studentId);
        if (studentUser == null) {
            log.warn("[BUILD-ASSIGN-TOPIC-INSTRUCTOR] Student not found for studentId={}", studentId);
            return null;
        }

        StudentInfoResponse studentInfo = StudentInfoResponse.builder()
                .id(studentUser.getId())
                .personCode(studentUser.getUsername())
                .fullName(studentUser.getFullName())
                .email(studentUser.getEmail())
                .dateOfBirth(studentUser.getDateOfBirth())
                .gender(studentUser.getGender())
                .classGroup(resolveClassGroupCode(studentUser.getClassGroupId()))
                .build();

        List<InstructorAssignment> assignments = instructorAssignmentRepository.findByStudentId(studentId);
        List<InstructorAssignment> validAssignments = assignments.stream()
                .filter(a -> a.getStatus() != AssignmentStatus.REPLACED && a.getStatus() != AssignmentStatus.REJECTED)
                .collect(Collectors.toList());

        List<StudentAssignTopicInstructorResponse.InstructorBasicInfo> instructorInfos = validAssignments.stream()
                .map(assignment -> {
                    try {
                        FetcherUserByIdResponse instructorUser = fetchUserById(assignment.getInstructorId());
                        if (instructorUser == null) {
                            return null;
                        }

                        return StudentAssignTopicInstructorResponse.InstructorBasicInfo.builder()
                                .fullName(instructorUser.getFullName())
                                .degrees(instructorUser.getDegreesList())
                                .mode(assignment.getMode())
                                .build();
                    } catch (Exception e) {
                        log.error("[BUILD-ASSIGN-TOPIC-INSTRUCTOR] Error fetching instructor={}",
                                assignment.getInstructorId(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        StudentAssignTopicInstructorResponse.TopicBasicInfo topicBasicInfo = null;
        if (registration.getTopicId() != null) {
            Optional<Topic> topicOpt = topicRepository.findById(registration.getTopicId());
            if (topicOpt.isPresent()) {
                Topic topic = topicOpt.get();
                topicBasicInfo = StudentAssignTopicInstructorResponse.TopicBasicInfo.builder()
                        .id(topic.getId())
                        .title(topic.getTitle())
                        .titleEn(topic.getTitleEn())
                        .build();
            }
        }

        LocalDate expectedEndDate = null;
        if (registration.getAssignedDate() != null) {
            String cohortId = studentUser.getCohortId();
            expectedEndDate = calculateExpectedEndDate(cohortId, registration.getAssignedDate());
        }

        List<String> extensionIds = registration.getExtensionIds() != null
                ? new ArrayList<>(registration.getExtensionIds())
                : Collections.emptyList();

        Map<StageKey, LocalDate> stageDeadlines = null;
        if (registration.getStageDeadlines() != null && !registration.getStageDeadlines().isEmpty()) {
            stageDeadlines = new EnumMap<>(StageKey.class);
            stageDeadlines.putAll(registration.getStageDeadlines());
        }

        // Build decision info if available
        StudentAssignTopicInstructorResponse.DecisionInfo decisionInfo = null;
        if (registration.getDecisionId() != null && !registration.getDecisionId().isEmpty()) {
            try {
                Optional<vn.fit.iuh.thesis_service.domain.committee.Decision> decisionOpt = 
                        decisionRepository.findById(registration.getDecisionId());
                if (decisionOpt.isPresent()) {
                    vn.fit.iuh.thesis_service.domain.committee.Decision decision = decisionOpt.get();
                    decisionInfo = StudentAssignTopicInstructorResponse.DecisionInfo.builder()
                            .id(decision.getId())
                            .decisionNumber(decision.getDecisionNumber())
                            .decisionType(decision.getDecisionType())
                            .decisionDate(decision.getDecisionDate())
                            .issuedBy(decision.getIssuedBy())
                            .build();
                    log.debug("[BUILD-ASSIGN-TOPIC-INSTRUCTOR] Found decision info for student {}: {}", 
                            studentId, decision.getDecisionNumber());
                }
            } catch (Exception e) {
                log.error("[BUILD-ASSIGN-TOPIC-INSTRUCTOR] Error fetching decision for student {}: {}", 
                        studentId, e.getMessage());
            }
        }

        return StudentAssignTopicInstructorResponse.builder()
                .id(studentId)
                .registrationId(registration.getId())
                .student(studentInfo)
                .instructors(instructorInfos)
                .topic(topicBasicInfo)
                .assignedDate(registration.getAssignedDate())
                .expectedEndDate(expectedEndDate)
                .endedDate(registration.getEndedDate())
                .status(registration.getStatus())
                .decision(decisionInfo)
                .extensionIds(extensionIds)
                .stageDeadlines(stageDeadlines)
                .build();
    }

    private LocalDate calculateExpectedEndDate(String cohortId, LocalDate assignedDate) {
        if (cohortId == null || cohortId.isEmpty() || assignedDate == null) {
            return null;
        }

        try {
            Cohort cohort = cohortRepository.findById(cohortId).orElse(null);
            if (cohort == null || cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
                log.warn("[CALCULATE-EXPECTED-END] No cohort or program version info found, cohortId={}", cohortId);
                return null;
            }

            String programVersionId = cohort.getProgramVersionInfo().get(0).getProgramVersionId();

            ProgramVersion programVersion = programVersionRepository.findById(programVersionId).orElse(null);
            if (programVersion == null || programVersion.getStageMeta() == null) {
                log.warn("[CALCULATE-EXPECTED-END] No program version or stage meta found, programVersionId={}",
                        programVersionId);
                return null;
            }

            Optional<StageMeta> thesisExecutionMeta = programVersion.getStageMeta().stream()
                    .filter(meta -> meta.getStageKey() == StageKey.THESIS_EXECUTION)
                    .findFirst();
            log.info("[CALCULATE-EXPECTED-END] Thesis execution meta: {}", thesisExecutionMeta);
            if (thesisExecutionMeta.isEmpty() || thesisExecutionMeta.get().getDuration() == null) {
                log.warn("[CALCULATE-EXPECTED-END] No THESIS_EXECUTION duration found");
                return null;
            }

            Integer durationDays = thesisExecutionMeta.get().getDuration();
            log.info("[CALCULATE-EXPECTED-END] Duration days: {}", durationDays);
            return assignedDate.plusDays(durationDays);

        } catch (Exception e) {
            log.error("[CALCULATE-EXPECTED-END] Error calculating expected end date, cohortId={}, error={}", cohortId,
                    e.getMessage());
            return null;
        }
    }

    public List<InstructorStudentResponse> getStudentsByInstructorId(String instructorId) {
        log.info("[GET-INSTRUCTOR-STUDENTS] Getting students for instructorId={}", instructorId);

        List<InstructorAssignment> assignments = instructorAssignmentRepository.findByInstructorId(instructorId);

        if (assignments.isEmpty()) {
            log.info("[GET-INSTRUCTOR-STUDENTS] No assignments found for instructorId={}", instructorId);
            return Collections.emptyList();
        }

        List<InstructorStudentResponse> studentResponses = assignments.stream()
                .map(assignment -> {
                    try {
                        FetcherUserByIdResponse studentUser = fetchUserById(assignment.getStudentId());
                        if (studentUser == null) {
                            return null;
                        }

                        String topicTitle = null;
                        String topicTitleEn = null;
                        List<StudentRegistration> registrations = studentRegistrationRepository
                                .findByStudentId(assignment.getStudentId());
                        StudentRegistration registration = registrations.isEmpty() ? null : registrations.get(0);

                        if (registration != null && registration.getTopicId() != null) {
                            TopicInfo topicInfo = extractTopicInfo(registration.getTopicId());
                            topicTitle = topicInfo.title;
                            topicTitleEn = topicInfo.titleEn;
                        }

                        return InstructorStudentResponse.builder()
                                .studentId(studentUser.getId())
                                .personCode(studentUser.getUsername())
                                .fullName(studentUser.getFullName())
                                .email(studentUser.getEmail())
                                .classGroup(resolveClassGroupCode(studentUser.getClassGroupId()))
                                .mode(assignment.getMode())
                                .status(assignment.getStatus())
                                .topicTitle(topicTitle)
                                .topicTitleEn(topicTitleEn)
                                .thesisWorkDirection(studentUser.getThesisWorkDirection())
                                .assignedDate(registration != null ? registration.getAssignedDate() : null)
                                .endedDate(registration != null ? registration.getEndedDate() : null)
                                .build();
                    } catch (Exception e) {
                        log.error("[GET-INSTRUCTOR-STUDENTS] Error fetching student={}", assignment.getStudentId(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        log.info("[GET-INSTRUCTOR-STUDENTS] Retrieved {} students for instructorId={}", studentResponses.size(),
                instructorId);

        return studentResponses;
    }

    private ProgramVersion resolveProgramVersionForStudent(String cohortId, String masterTrackValue) {
        if (cohortId == null || cohortId.trim().isEmpty()) {
            return null;
        }

        Cohort cohort = cohortRepository.findById(cohortId).orElse(null);
        if (cohort == null || cohort.getProgramVersionInfo() == null || cohort.getProgramVersionInfo().isEmpty()) {
            log.warn("[RESOLVE-PROGRAM-VERSION] No program version info found for cohortId={}", cohortId);
            return null;
        }

        List<ProgramVersionInfo> infos = cohort.getProgramVersionInfo();
        ProgramVersion candidate = null;

        if (masterTrackValue != null && !masterTrackValue.trim().isEmpty()) {
            try {
                MasterTrack masterTrack = MasterTrack.valueOf(masterTrackValue);
                candidate = infos.stream()
                        .map(info -> programVersionRepository.findById(info.getProgramVersionId()).orElse(null))
                        .filter(Objects::nonNull)
                        .filter(pv -> pv.getTrack() == masterTrack)
                        .findFirst()
                        .orElse(null);
            } catch (IllegalArgumentException ex) {
                log.warn("[RESOLVE-PROGRAM-VERSION] Invalid masterTrack={}, cohortId={}", masterTrackValue, cohortId);
            }
        }

        if (candidate == null) {
            String programVersionId = infos.get(0).getProgramVersionId();
            candidate = programVersionRepository.findById(programVersionId).orElse(null);
        }

        return candidate;
    }

    private static class TopicInfo {
        final String title;
        final String titleEn;

        TopicInfo(String title, String titleEn) {
            this.title = title;
            this.titleEn = titleEn;
        }
    }

    private static class InstructorAssignmentContext {
        final InstructorAssignment assignment;
        final InstructorInfoResponse instructorInfo;

        InstructorAssignmentContext(InstructorAssignment assignment, InstructorInfoResponse instructorInfo) {
            this.assignment = assignment;
            this.instructorInfo = instructorInfo;
        }
    }
}