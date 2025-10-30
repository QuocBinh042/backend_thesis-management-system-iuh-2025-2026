package vn.fit.iuh.thesis_service.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersion;
import vn.fit.iuh.thesis_service.domain.academic.StageMeta;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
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
import vn.fit.iuh.thesis_service.services.EstablishmentDecisionHelper;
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
    private final EstablishmentDecisionHelper establishmentDecisionHelper;

    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClientStudentServiceBlockingStub;

    private String resolveClassGroupCode(String classGroupId) {
        return classGroupRepository.findById(classGroupId)
                .map(ClassGroup::getCode)
                .orElse("Chưa cập nhật");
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
        try {
            FetcherUserByIdResponse student = userGrpcClientStudentServiceBlockingStub
                    .fetcherUserById(FetcherUserByIdRequest.newBuilder().setId(studentId).build());
            return buildStudentInfo(student);
        } catch (Exception e) {
            log.warn("Failed to fetch student basic info for studentId={}", studentId);
            return null;
        }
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
                .degrees(instructor.getDegreesList())
                .masterStudentCount(instructor.getMasterStudentCount())
                .doctoralStudentCount(instructor.getDoctoralStudentCount())
                .build();
    }

    public InstructorInfoResponse getInstructorInfoById(String instructorId) {
        try {
            FetcherUserByIdResponse instructor = userGrpcClientStudentServiceBlockingStub
                    .fetcherUserById(FetcherUserByIdRequest.newBuilder().setId(instructorId).build());
            return buildInstructorInfo(instructor);
        } catch (Exception e) {
            log.warn("Failed to fetch instructor basic info for instructorId={}", instructorId);
            return null;
        }
    }

    public InstructorInfoResponse getInstructorInfoByIdWithSnapshot(String instructorId, LocalDate effectiveDate) {
        try {
            FetcherUserByIdResponse instructor = userGrpcClientStudentServiceBlockingStub
                    .fetcherUserById(FetcherUserByIdRequest.newBuilder().setId(instructorId).build());

            if (effectiveDate != null) {
                AcademicHistoryResponse historySnapshot = academicHistoryService
                        .getAcademicHistoriesSnapshot(instructorId, effectiveDate);

                if (historySnapshot != null) {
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
                            .degrees(degreeStrings != null ? degreeStrings : instructor.getDegreesList())
                            .masterStudentCount(instructor.getMasterStudentCount())
                            .doctoralStudentCount(instructor.getDoctoralStudentCount())
                            .build();
                }
            }

            // If no effective date or no history snapshot, return current info
            return buildInstructorInfo(instructor);
        } catch (Exception e) {
            log.warn("Failed to fetch instructor info with snapshot for instructorId={}, effectiveDate={}",
                    instructorId, effectiveDate);
            return null;
        }
    }

    public StudentRegistrationDetailResponse buildStudentRegistrationDetailResponse(StudentRegistration registration, LocalDate providedDecisionDate) {
        try {
            StudentInfoResponse studentInfo = getStudentInfoById(registration.getStudentId());
            if (studentInfo == null) {
                log.warn("[BUILD-REGISTRATION-DETAIL] Student info not found for studentId={}",
                        registration.getStudentId());
                return null;
            }

            String topicTitle = null;
            String topicTitleEn = null;
            if (registration.getTopicId() != null) {
                Optional<Topic> topicOpt = topicRepository.findById(registration.getTopicId());
                if (topicOpt.isPresent()) {
                    Topic topic = topicOpt.get();
                    topicTitle = topic.getTitle();
                    topicTitleEn = topic.getTitleEn();
                }
            }

            List<InstructorAssignmentInfo> instructors = new ArrayList<>();
            List<String> assignmentIds = registration.getInstructorAssignmentIds();

            LocalDate decisionDate = providedDecisionDate != null 
                ? providedDecisionDate 
                : establishmentDecisionHelper.getEstablishmentDecisionDate(registration.getRegistrationPeriodId());
            final LocalDate finalDecisionDate = decisionDate;

            if (assignmentIds != null && !assignmentIds.isEmpty()) {
                log.info(
                        "[BUILD-REGISTRATION-DETAIL] Processing {} instructor assignments for registrationId={}, assignmentIds={}",
                        assignmentIds.size(), registration.getId(), assignmentIds);

                List<InstructorAssignment> assignments = instructorAssignmentRepository.findAllById(assignmentIds);
                log.info("[BUILD-REGISTRATION-DETAIL] Found {} assignments in database for assignmentIds={}",
                        assignments.size(), assignmentIds);

                for (InstructorAssignment assignment : assignments) {
                    log.info(
                            "[BUILD-REGISTRATION-DETAIL] Assignment details: id={}, instructorId={}, mode={}, studentId={}",
                            assignment.getId(), assignment.getInstructorId(), assignment.getMode(),
                            assignment.getStudentId());
                }

                instructors = assignments
                        .stream()
                        .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                                && a.getStatus() != AssignmentStatus.REJECTED)
                        .map(assignment -> {
                            try {
                                log.info(
                                        "[BUILD-REGISTRATION-DETAIL] Processing assignment id={}, instructorId={}, mode={}",
                                        assignment.getId(), assignment.getInstructorId(), assignment.getMode());

                                InstructorInfoResponse instructorInfo;
                                if (finalDecisionDate != null) {
                                    instructorInfo = getInstructorInfoByIdWithSnapshot(assignment.getInstructorId(),
                                            finalDecisionDate);
                                } else {
                                    instructorInfo = getInstructorInfoById(assignment.getInstructorId());
                                }
                                if (instructorInfo == null) {
                                    log.warn(
                                            "[BUILD-REGISTRATION-DETAIL] Instructor info not found for assignmentId={}, instructorId={}",
                                            assignment.getId(), assignment.getInstructorId());
                                    return null;
                                }

                                InstructorAssignmentInfo result = InstructorAssignmentInfo.builder()
                                        .instructorName(instructorInfo.getFullName())
                                        .mode(assignment.getMode() != null ? assignment.getMode().toString() : null)
                                        .degrees(instructorInfo.getDegrees() != null ? instructorInfo.getDegrees()
                                                : new ArrayList<>())
                                        .build();

                                log.info(
                                        "[BUILD-REGISTRATION-DETAIL] Successfully built instructor assignment for assignmentId={}, instructorName={}, mode={}, degrees={}",
                                        assignment.getId(), instructorInfo.getFullName(), assignment.getMode(),
                                        instructorInfo.getDegrees());

                                return result;
                            } catch (Exception e) {
                                log.error("[BUILD-REGISTRATION-DETAIL] Error processing assignment id={}, error={}",
                                        assignment.getId(), e.getMessage(), e);
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                log.info(
                        "[BUILD-REGISTRATION-DETAIL] Successfully processed {} instructor assignments for registrationId={}, final instructors={}",
                        instructors.size(), registration.getId(),
                        instructors.stream().map(i -> i.getInstructorName()).collect(Collectors.toList()));
            } else {
                log.info("[BUILD-REGISTRATION-DETAIL] No instructor assignments found for registrationId={}",
                        registration.getId());
            }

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
                    .topicTitle(topicTitle)
                    .topicTitleEn(topicTitleEn)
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

    public StudentRegistrationInstructorDetailResponse buildStudentRegistrationResponse(
            StudentRegistration studentRegistration) {
        StudentInfoResponse studentInfo = getStudentInfoById(studentRegistration.getStudentId());

        LocalDate decisionDate = establishmentDecisionHelper
                .getEstablishmentDecisionDate(studentRegistration.getRegistrationPeriodId());
        final LocalDate finalDecisionDate = decisionDate;

        List<InstructorDetailAssignmentResponse> instructorDetailAssignments = new ArrayList<>();
        if (studentRegistration.getInstructorAssignmentIds() != null
                && !studentRegistration.getInstructorAssignmentIds().isEmpty()) {
            instructorDetailAssignments = instructorAssignmentRepository
                    .findAllById(studentRegistration.getInstructorAssignmentIds())
                    .stream()
                    .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                            && a.getStatus() != AssignmentStatus.REJECTED)
                    .map(assignment -> {
                        try {
                            InstructorInfoResponse instructor;
                            if (finalDecisionDate != null) {
                                instructor = getInstructorInfoByIdWithSnapshot(assignment.getInstructorId(),
                                        finalDecisionDate);
                            } else {
                                instructor = getInstructorInfoById(assignment.getInstructorId());
                            }
                            if (instructor == null)
                                return null;

                            return InstructorDetailAssignmentResponse.builder()
                                    .instructor(instructor)
                                    .mode(assignment.getMode())
                                    .status(assignment.getStatus())
                                    .build();
                        } catch (Exception e) {
                            log.warn("Failed to fetch instructor data for assignmentId={}, error={}",
                                    assignment.getId(), e.getMessage());
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }

        TopicResponse topicInfo = null;
        if (studentRegistration.getTopicId() != null) {
            Topic topic = topicRepository.findById(studentRegistration.getTopicId()).orElse(null);
            if (topic != null) {
                topicInfo = TopicResponse.builder()
                        .id(topic.getId())
                        .title(topic.getTitle())
                        .titleEn(topic.getTitleEn())
                        .status(topic.getStatus())
                        .histories(topic.getHistories())
                        .build();
            }
        }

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

    public List<String> getStudentIdsByCohortAndMajor(String cohortId, String majorId) {
        log.info("[GET-STUDENT-IDS] Fetching students for cohortId={}, majorId={}", cohortId, majorId);

        try {
            GetStudentsByCohortAndMajorRequest request = vn.iuh.grpc.GetStudentsByCohortAndMajorRequest.newBuilder()
                    .setCohortId(cohortId)
                    .setMajorId(majorId)
                    .build();

            GetStudentsByCohortAndMajorResponse response = userGrpcClientStudentServiceBlockingStub
                    .getStudentsByCohortAndMajor(request);

            List<String> studentIds = response.getStudentIdsList();
            log.info("[GET-STUDENT-IDS] Found {} students for cohortId={}, majorId={}",
                    studentIds.size(), cohortId, majorId);
            return studentIds;
        } catch (Exception e) {
            log.error("[GET-STUDENT-IDS] Failed to fetch students, cohortId={}, majorId={}, error={}",
                    cohortId, majorId, e.getMessage());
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

        List<InstructorAssignment> allAssignments = instructorAssignmentRepository.findByStudentId(studentId);
        List<InstructorAssignment> validAssignments = allAssignments.stream()
                .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                        && a.getStatus() != AssignmentStatus.REJECTED)
                .collect(Collectors.toList());

        log.debug(
                "[BUILD-STUDENT-WITH-ASSIGNMENTS] Found {} total assignments, {} valid (non-replaced/rejected) for studentId={}",
                allAssignments.size(), validAssignments.size(), studentId);

        List<InstructorDetailAssignmentResponse> instructorDetailAssignments = validAssignments.stream()
                .map(assignment -> {
                    InstructorInfoResponse instructor = getInstructorInfoById(assignment.getInstructorId());
                    if (instructor == null)
                        return null;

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
                .build();
    }

    public StudentRegistrationDetailResponse buildStudentRegistrationDetailResponse(StudentRegistration registration) {
        try {
            StudentInfoResponse studentInfo = getStudentInfoById(registration.getStudentId());
            if (studentInfo == null) {
                log.warn("[BUILD-REGISTRATION-DETAIL] Student info not found for studentId={}",
                        registration.getStudentId());
                return null;
            }

            String topicTitle = null;
            String topicTitleEn = null;
            if (registration.getTopicId() != null) {
                Optional<Topic> topicOpt = topicRepository.findById(registration.getTopicId());
                if (topicOpt.isPresent()) {
                    Topic topic = topicOpt.get();
                    topicTitle = topic.getTitle();
                    topicTitleEn = topic.getTitleEn();
                }
            }

            List<InstructorAssignmentInfo> instructors = new ArrayList<>();
            List<String> assignmentIds = registration.getInstructorAssignmentIds();

            LocalDate decisionDate = establishmentDecisionHelper.getEstablishmentDecisionDate(registration.getRegistrationPeriodId());
            final LocalDate finalDecisionDate = decisionDate;

            if (assignmentIds != null && !assignmentIds.isEmpty()) {
                log.info(
                        "[BUILD-REGISTRATION-DETAIL] Processing {} instructor assignments for registrationId={}, assignmentIds={}",
                        assignmentIds.size(), registration.getId(), assignmentIds);

                List<InstructorAssignment> assignments = instructorAssignmentRepository.findAllById(assignmentIds);
                log.info("[BUILD-REGISTRATION-DETAIL] Found {} assignments in database for assignmentIds={}",
                        assignments.size(), assignmentIds);

                for (InstructorAssignment assignment : assignments) {
                    log.info(
                            "[BUILD-REGISTRATION-DETAIL] Assignment details: id={}, instructorId={}, mode={}, studentId={}",
                            assignment.getId(), assignment.getInstructorId(), assignment.getMode(),
                            assignment.getStudentId());
                }

                instructors = assignments
                        .stream()
                        .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                                && a.getStatus() != AssignmentStatus.REJECTED)
                        .map(assignment -> {
                            try {
                                log.info(
                                        "[BUILD-REGISTRATION-DETAIL] Processing assignment id={}, instructorId={}, mode={}",
                                        assignment.getId(), assignment.getInstructorId(), assignment.getMode());

                                InstructorInfoResponse instructorInfo;
                                if (finalDecisionDate != null) {
                                    instructorInfo = getInstructorInfoByIdWithSnapshot(assignment.getInstructorId(),
                                            finalDecisionDate);
                                } else {
                                    instructorInfo = getInstructorInfoById(assignment.getInstructorId());
                                }
                                if (instructorInfo == null) {
                                    log.warn(
                                            "[BUILD-REGISTRATION-DETAIL] Instructor info not found for assignmentId={}, instructorId={}",
                                            assignment.getId(), assignment.getInstructorId());
                                    return null;
                                }

                                InstructorAssignmentInfo result = InstructorAssignmentInfo.builder()
                                        .instructorName(instructorInfo.getFullName())
                                        .mode(assignment.getMode() != null ? assignment.getMode().toString() : null)
                                        .degrees(instructorInfo.getDegrees() != null ? instructorInfo.getDegrees()
                                                : new ArrayList<>())
                                        .build();

                                log.info(
                                        "[BUILD-REGISTRATION-DETAIL] Successfully built instructor assignment for assignmentId={}, instructorName={}, mode={}, degrees={}",
                                        assignment.getId(), instructorInfo.getFullName(), assignment.getMode(),
                                        instructorInfo.getDegrees());

                                return result;
                            } catch (Exception e) {
                                log.error("[BUILD-REGISTRATION-DETAIL] Error processing assignment id={}, error={}",
                                        assignment.getId(), e.getMessage(), e);
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                log.info(
                        "[BUILD-REGISTRATION-DETAIL] Successfully processed {} instructor assignments for registrationId={}, final instructors={}",
                        instructors.size(), registration.getId(),
                        instructors.stream().map(i -> i.getInstructorName()).collect(Collectors.toList()));
            } else {
                log.info("[BUILD-REGISTRATION-DETAIL] No instructor assignments found for registrationId={}",
                        registration.getId());
            }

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
                    .topicTitle(topicTitle)
                    .topicTitleEn(topicTitleEn)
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

    public StudentApprovalDetailResponse buildStudentApprovalDetailResponse(StudentRegistration registration) {
        try {
            StudentInfoResponse studentInfo = getStudentInfoById(registration.getStudentId());
            if (studentInfo == null) {
                log.warn("[BUILD-APPROVAL-DETAIL] Student info not found for studentId={}",
                        registration.getStudentId());
                return null;
            }

            String topicTitle = null;
            String topicTitleEn = null;
            if (registration.getTopicId() != null) {
                Optional<Topic> topicOpt = topicRepository.findById(registration.getTopicId());
                if (topicOpt.isPresent()) {
                    Topic topic = topicOpt.get();
                    topicTitle = topic.getTitle();
                    topicTitleEn = topic.getTitleEn();
                }
            }

            List<StudentApprovalDetailResponse.InstructorBasicInfo> instructors = new ArrayList<>();
            List<String> assignmentIds = registration.getInstructorAssignmentIds();

            // Get decisionDate from ESTABLISHMENT decision for the period
            LocalDate decisionDate = establishmentDecisionHelper.getEstablishmentDecisionDate(registration.getRegistrationPeriodId());
            final LocalDate finalDecisionDate = decisionDate;

            if (assignmentIds != null && !assignmentIds.isEmpty()) {
                List<InstructorAssignment> assignments = instructorAssignmentRepository.findAllById(assignmentIds);

                instructors = assignments
                        .stream()
                        .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                                && a.getStatus() != AssignmentStatus.REJECTED)
                        .map(assignment -> {
                            try {
                                InstructorInfoResponse instructorInfo;
                                if (finalDecisionDate != null) {
                                    instructorInfo = getInstructorInfoByIdWithSnapshot(assignment.getInstructorId(),
                                            finalDecisionDate);
                                } else {
                                    instructorInfo = getInstructorInfoById(assignment.getInstructorId());
                                }
                                if (instructorInfo == null) {
                                    return null;
                                }

                                return StudentApprovalDetailResponse.InstructorBasicInfo.builder()
                                        .instructorName(instructorInfo.getFullName())
                                        .mode(assignment.getMode() != null ? assignment.getMode().toString() : null)
                                        .degrees(instructorInfo.getDegrees() != null ? instructorInfo.getDegrees()
                                                : new ArrayList<>())
                                        .build();
                            } catch (Exception e) {
                                log.error("[BUILD-APPROVAL-DETAIL] Error processing assignment id={}, error={}",
                                        assignment.getId(), e.getMessage(), e);
                                return null;
                            }
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
            }

            return StudentApprovalDetailResponse.builder()
                    .id(registration.getId())
                    .studentId(registration.getStudentId())
                    .personCode(studentInfo.getPersonCode())
                    .fullName(studentInfo.getFullName())
                    .dateOfBirth(studentInfo.getDateOfBirth())
                    .classGroup(studentInfo.getClassGroup())
                    .gender(studentInfo.getGender())
                    .email(studentInfo.getEmail())
                    .topicTitle(topicTitle)
                    .topicTitleEn(topicTitleEn)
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

            List<InstructorAssignment> assignments = instructorAssignmentRepository.findByStudentId(studentId);

            List<StudentInstructorApprovalResponse.InstructorApprovalAssignment> instructorDetailAssignments = assignments
                    .stream()
                    .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                            && a.getStatus() != AssignmentStatus.REJECTED)
                    .map(assignment -> {
                        try {
                            FetcherUserByIdResponse instructorUser = userGrpcClientStudentServiceBlockingStub
                                    .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                            .setId(assignment.getInstructorId()).build());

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
                    .thesisWorkDirection(null)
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

        FetcherUserByIdResponse studentUser = userGrpcClientStudentServiceBlockingStub
                .fetcherUserById(FetcherUserByIdRequest.newBuilder().setId(studentId).build());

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

        List<InstructorAssignment> assignments = instructorAssignmentRepository
                .findByStudentId(studentId);

        List<StudentTopicApprovalResponse.InstructorBasicTopicInfo> instructorInfos = assignments.stream()
                .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                        && a.getStatus() != AssignmentStatus.REJECTED)
                .map(assignment -> {
                    try {
                        FetcherUserByIdResponse instructorUser = userGrpcClientStudentServiceBlockingStub
                                .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                        .setId(assignment.getInstructorId()).build());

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
                        log.error("[BUILD-TOPIC-APPROVAL] Error fetching instructor={}",
                                assignment.getInstructorId(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        TopicResponse topicResponse = null;
        if (registration.getTopicId() != null) {
            Optional<Topic> topicOpt = topicRepository.findById(registration.getTopicId());
            if (topicOpt.isPresent()) {
                Topic topic = topicOpt.get();
                topicResponse = TopicResponse.builder()
                        .id(topic.getId())
                        .title(topic.getTitle())
                        .titleEn(topic.getTitleEn())
                        .status(topic.getStatus())
                        .histories(topic.getHistories())
                        .build();
            }
        }

        return StudentTopicApprovalResponse.builder()
                .id(studentId)
                .registrationId(registration.getId())
                .student(studentInfo)
                .instructors(instructorInfos)
                .topic(topicResponse)
                .thesisWorkDirection(studentUser.getThesisWorkDirection())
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

        FetcherUserByIdResponse studentUser = userGrpcClientStudentServiceBlockingStub
                .fetcherUserById(FetcherUserByIdRequest.newBuilder().setId(studentId).build());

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

        List<InstructorAssignment> assignments = instructorAssignmentRepository
                .findByStudentId(studentId);

        List<StudentAssignTopicInstructorResponse.InstructorBasicInfo> instructorInfos = assignments.stream()
                .filter(a -> a.getStatus() != AssignmentStatus.REPLACED
                        && a.getStatus() != AssignmentStatus.REJECTED)
                .map(assignment -> {
                    try {
                        FetcherUserByIdResponse instructorUser = userGrpcClientStudentServiceBlockingStub
                                .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                        .setId(assignment.getInstructorId()).build());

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
            log.error("[CALCULATE-EXPECTED-END] Error calculating expected end date, cohortId={}, error={}",
                    cohortId, e.getMessage());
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
                        FetcherUserByIdResponse studentUser = userGrpcClientStudentServiceBlockingStub
                                .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                        .setId(assignment.getStudentId()).build());

                        if (studentUser == null) {
                            return null;
                        }

                        String topicTitle = null;
                        String topicTitleEn = null;
                        List<StudentRegistration> registrations = studentRegistrationRepository
                                .findByStudentId(assignment.getStudentId());

                        StudentRegistration registration = registrations.isEmpty() ? null : registrations.get(0);

                        if (registration != null && registration.getTopicId() != null) {
                            Optional<Topic> topicOpt = topicRepository.findById(registration.getTopicId());
                            if (topicOpt.isPresent()) {
                                Topic topic = topicOpt.get();
                                topicTitle = topic.getTitle();
                                topicTitleEn = topic.getTitleEn();
                            }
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
                        log.error("[GET-INSTRUCTOR-STUDENTS] Error fetching student={}",
                                assignment.getStudentId(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        log.info("[GET-INSTRUCTOR-STUDENTS] Retrieved {} students for instructorId={}",
                studentResponses.size(), instructorId);

        return studentResponses;
    }

    

}
