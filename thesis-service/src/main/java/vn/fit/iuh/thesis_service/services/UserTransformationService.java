package vn.fit.iuh.thesis_service.services;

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
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
import vn.fit.iuh.thesis_service.domain.registration.InstructorAssignment;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorDetailAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentWithAssignmentsResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorAssignmentInfo;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorAssignmentRepository;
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

    public StudentRegistrationInstructorDetailResponse buildStudentRegistrationResponse(
            StudentRegistration studentRegistration) {
        StudentInfoResponse studentInfo = getStudentInfoById(studentRegistration.getStudentId());
        List<InstructorDetailAssignmentResponse> instructorDetailAssignments = new ArrayList<>();
        if (studentRegistration.getInstructorAssignmentIds() != null
                && !studentRegistration.getInstructorAssignmentIds().isEmpty()) {
            instructorDetailAssignments = instructorAssignmentRepository
                    .findAllById(studentRegistration.getInstructorAssignmentIds())
                    .stream()
                    .map(assignment -> {
                        try {
                            InstructorInfoResponse instructor = getInstructorInfoById(assignment.getInstructorId());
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
            GetStudentsByCohortAndMajorRequest request = 
                vn.iuh.grpc.GetStudentsByCohortAndMajorRequest.newBuilder()
                    .setCohortId(cohortId)
                    .setMajorId(majorId)
                    .build();
            
            GetStudentsByCohortAndMajorResponse response = 
                userGrpcClientStudentServiceBlockingStub.getStudentsByCohortAndMajor(request);
            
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
        
        log.debug("[BUILD-STUDENT-WITH-ASSIGNMENTS] Found {} total assignments, {} valid (non-replaced/rejected) for studentId={}", 
                allAssignments.size(), validAssignments.size(), studentId);
        
        List<InstructorDetailAssignmentResponse> instructorDetailAssignments = validAssignments.stream()
                .map(assignment -> {
                    InstructorInfoResponse instructor = getInstructorInfoById(assignment.getInstructorId());
                    if (instructor == null) return null;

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
                        .map(assignment -> {
                            try {
                                log.info(
                                        "[BUILD-REGISTRATION-DETAIL] Processing assignment id={}, instructorId={}, mode={}",
                                        assignment.getId(), assignment.getInstructorId(), assignment.getMode());

                                InstructorInfoResponse instructorInfo = getInstructorInfoById(
                                        assignment.getInstructorId());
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

}
