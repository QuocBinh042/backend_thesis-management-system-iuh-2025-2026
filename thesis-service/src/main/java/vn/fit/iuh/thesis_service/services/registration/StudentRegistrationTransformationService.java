package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Cohort;
import vn.fit.iuh.thesis_service.domain.academic.Faculty;
import vn.fit.iuh.thesis_service.domain.academic.Major;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationByPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationSimpleResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorAssignmentPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorSummaryResponse;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.academic.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.academic.MajorRepository;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;
import vn.fit.iuh.thesis_service.repositories.registration.SupervisorAssignmentRepository;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;
import vn.iuh.grpc.GetUserByIdRequest;
import vn.iuh.grpc.GetUserByIdResponse;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service responsible for transforming StudentRegistration entities to complex response DTOs
 * that require additional data fetching and business logic.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentRegistrationTransformationService {
    private final FacultyRepository facultyRepository;
    private final MajorRepository majorRepository;
    private final ClassGroupRepository classGroupRepository;
    private final CohortRepository cohortRepository;
    private final TopicRepository topicRepository;
    private final SupervisorAssignmentRepository supervisorAssignmentRepository;

    private final Map<String, Faculty> facultyCache = new ConcurrentHashMap<>();
    private final Map<String, Major> majorCache = new ConcurrentHashMap<>();
    private final Map<String, ClassGroup> classGroupCache = new ConcurrentHashMap<>();
    private final Map<String, Cohort> cohortCache = new ConcurrentHashMap<>();

    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClientStudentServiceBlockingStub;

    public StudentRegistrationByPeriodResponse transformToRegistrationResponse(
            StudentRegistration registration,
            Map<String, FetcherUserByIdResponse> studentMap
    ) {
        FetcherUserByIdResponse student = studentMap.get(registration.getStudentId());
        if (student == null) {
            throw new RuntimeException("Student data not found for registration: " + registration.getId());
        }

        StudentRegistrationByPeriodResponse.StudentInfo studentInfo = StudentRegistrationByPeriodResponse.StudentInfo.builder()
                .id(student.getId())
                .personCode(student.getUsername())
                .fullName(student.getFullName())
                .dateOfBirth(student.getDateOfBirth())
                .classGroup(resolveClassGroupCode(student.getClassGroupId()))
                .gender(student.getGender())
                .email(student.getEmail())
                .facultyId(student.getFacultyId())
                .facultyName(resolveFacultyName(student.getFacultyId()))
                .majorName(resolveMajorName(student.getMajorId()))
                .cohortName(resolveCohortName(student.getCohortId()))
                .build();

        StudentRegistrationByPeriodResponse.TopicInfo topicInfo = null;
        if (registration.getTopicId() != null) {
            Topic topic = topicRepository.findById(registration.getTopicId()).orElse(null);
            if (topic != null) {
                topicInfo = StudentRegistrationByPeriodResponse.TopicInfo.builder()
                        .id(topic.getId())
                        .title(topic.getTitle())
                        .titleEn(topic.getTitleEn())
                        .status(topic.getStatus() != null ? AssignmentStatus.valueOf(topic.getStatus().name()) : null)
                        .build();
            }
        }

        List<StudentRegistrationByPeriodResponse.SupervisorInfo> supervisors = Collections.emptyList();
        if (registration.getSupervisorAssignmentIds() != null && !registration.getSupervisorAssignmentIds().isEmpty()) {
            supervisors = supervisorAssignmentRepository.findAllById(registration.getSupervisorAssignmentIds())
                    .stream()
                    .map(assignment -> {
                        try {
                            FetcherUserByIdResponse supervisor = userGrpcClientStudentServiceBlockingStub
                                    .fetcherUserById(FetcherUserByIdRequest.newBuilder()
                                            .setId(assignment.getSupervisorId())
                                            .build());
                            return StudentRegistrationByPeriodResponse.SupervisorInfo.builder()
                                    .id(supervisor.getId())
                                    .personCode(supervisor.getUsername())
                                    .fullName(supervisor.getFullName())
                                    .email(supervisor.getEmail())
                                    .phoneNumber(supervisor.getPhoneNumber())
                                    .organization(supervisor.getOrganization())
                                    .mode(assignment.getMode())
                                    .status(assignment.getStatus())
                                    .masterStudentCount(supervisor.getMasterStudentCount())
                                    .doctoralStudentCount(supervisor.getDoctoralStudentCount())
                                    .degrees(supervisor.getDegreesList().stream()
                                            .map(AcademicDegree::valueOf)
                                            .collect(Collectors.toList()))
                                    .build();
                        } catch (Exception e) {
                            log.warn("Failed to fetch supervisor data for supervisorId={}, error={}",
                                    assignment.getSupervisorId(), e.getMessage());
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }

        return StudentRegistrationByPeriodResponse.builder()
                .id(registration.getId())
                .registrationStatus(registration.getRegistrationStatus())
                .assignedDate(registration.getAssignedDate())
                .endedDate(registration.getEndedDate())
                .student(studentInfo)
                .topic(topicInfo)
                .supervisors(supervisors)
                .build();
    }

    public StudentRegistrationSimpleResponse transformToSimpleRegistrationResponse(
            StudentRegistration registration,
            Map<String, FetcherUserByIdResponse> studentMap
    ) {
        FetcherUserByIdResponse student = studentMap.get(registration.getStudentId());
        if (student == null) {
            throw new RuntimeException("Student data not found for registration: " + registration.getId());
        }

        StudentRegistrationSimpleResponse.StudentInfo studentInfo = StudentRegistrationSimpleResponse.StudentInfo.builder()
                .id(student.getId())
                .personCode(student.getUsername())
                .fullName(student.getFullName())
                .dateOfBirth(student.getDateOfBirth())
                .classGroup(resolveClassGroupCode(student.getClassGroupId()))
                .gender(student.getGender())
                .email(student.getEmail())
                .facultyId(student.getFacultyId())
                .facultyName(resolveFacultyName(student.getFacultyId()))
                .majorName(resolveMajorName(student.getMajorId()))
                .cohortName(resolveCohortName(student.getCohortId()))
                .build();

        List<StudentRegistrationSimpleResponse.SupervisorInfo> supervisors = Collections.emptyList();
        if (registration.getSupervisorAssignmentIds() != null && !registration.getSupervisorAssignmentIds().isEmpty()) {
            supervisors = supervisorAssignmentRepository.findAllById(registration.getSupervisorAssignmentIds())
                    .stream()
                    .map(assignment -> StudentRegistrationSimpleResponse.SupervisorInfo.builder()
                            .mode(assignment.getMode())
                            .status(assignment.getStatus())
                            .build())
                    .collect(Collectors.toList());
        }

        return StudentRegistrationSimpleResponse.builder()
                .id(registration.getId())
                .registrationStatus(registration.getRegistrationStatus())
                .assignedDate(registration.getAssignedDate())
                .endedDate(registration.getEndedDate())
                .student(studentInfo)
                .supervisors(supervisors)
                .build();
    }

    private String resolveFacultyName(String facultyId) {
        if (facultyId == null) return "Unknown Faculty";
        Faculty cached = facultyCache.computeIfAbsent(facultyId, id -> facultyRepository.findById(id).orElse(null));
        return cached != null ? cached.getName() : "Unknown Faculty";
    }

    private String resolveClassGroupCode(String classGroupId) {
        if (classGroupId == null) return "Unknown Class Group";
        ClassGroup cached = classGroupCache.computeIfAbsent(classGroupId, id -> classGroupRepository.findById(id).orElse(null));
        return cached != null ? cached.getCode() : "Unknown Class Group";
    }

    private String resolveMajorName(String majorId) {
        if (majorId == null) return "Unknown Major";
        Major cached = majorCache.computeIfAbsent(majorId, id -> majorRepository.findById(id).orElse(null));
        return cached != null ? cached.getName() : "Unknown Major";
    }

    private String resolveCohortName(String cohortId) {
        if (cohortId == null) return "Unknown Cohort";
        Cohort cached = cohortCache.computeIfAbsent(cohortId, id -> cohortRepository.findById(id).orElse(null));
        return cached != null ? cached.getName() : "Unknown Cohort";
    }

    public SupervisorAssignmentPeriodResponse.SupervisorInfo buildSupervisorInfoForAssignmentPeriod(String instructorId) {
        GetUserByIdResponse userResponse = userGrpcClientStudentServiceBlockingStub.getUserById(
                GetUserByIdRequest.newBuilder().setUserId(instructorId).build()
        );
        List<AcademicDegree> degrees = userResponse.getDegreesList().stream()
                .map(AcademicDegree::valueOf)
                .toList();

        return new SupervisorAssignmentPeriodResponse.SupervisorInfo(
                userResponse.getId(),
                userResponse.getUsername(),
                userResponse.getFullName(),
                userResponse.getEmail(),
                userResponse.getOrganization(),
                userResponse.getPosition(),
                degrees,
                userResponse.getIsInternal(),
                userResponse.getFacultyName()
        );
    }

    public SupervisorSummaryResponse buildSupervisorSummary(String instructorId) {
        FetcherUserByIdResponse userResponse = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                FetcherUserByIdRequest.newBuilder().setId(instructorId).build()
        );
        String facultyName = facultyRepository.findById(userResponse.getFacultyId())
                .map(Faculty::getName)
                .orElse("Unknown Faculty");
        List<String> degrees = userResponse.getDegreesList().stream().toList();

        return SupervisorSummaryResponse.builder()
                .id(userResponse.getId())
                .personCode(userResponse.getUsername())
                .fullName(userResponse.getFullName())
                .email(userResponse.getEmail())
                .organization(userResponse.getOrganization())
                .position(userResponse.getPosition())
                .degrees(degrees)
                .isInternal(userResponse.getIsInternal())
                .facultyName(facultyName)
                .masterCount(userResponse.getMasterStudentCount())
                .doctoralCount(userResponse.getDoctoralStudentCount())
                .build();
    }
}
