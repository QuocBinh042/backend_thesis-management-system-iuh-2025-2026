package vn.fit.iuh.thesis_service.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import vn.fit.iuh.thesis_service.domain.academic.ClassGroup;
import vn.fit.iuh.thesis_service.domain.academic.Topic;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorDetailAssignmentResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentRegistrationInstructorDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorAssignmentInfo;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.academic.TopicRepository;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorAssignmentRepository;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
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
    
    public StudentRegistrationInstructorDetailResponse buildStudentRegistrationResponse(StudentRegistration studentRegistration) {
        StudentInfoResponse studentInfo = getStudentInfoById(studentRegistration.getStudentId());
        List<InstructorDetailAssignmentResponse> instructorDetailAssignments = new ArrayList<>();
        if (studentRegistration.getInstructorAssignmentIds() != null && !studentRegistration.getInstructorAssignmentIds().isEmpty()) {
            instructorDetailAssignments = instructorAssignmentRepository.findAllById(studentRegistration.getInstructorAssignmentIds())
                    .stream()
                    .map(assignment -> {
                        try {
                            InstructorInfoResponse instructor = getInstructorInfoById(assignment.getSupervisorId());
                            if (instructor == null) return null;
                            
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
                        .title(topic.getTitle())
                        .titleEn(topic.getTitleEn())
                        .build();
            }
        }

        return StudentRegistrationInstructorDetailResponse.builder()
                .id(studentRegistration.getId())
                .registrationId(studentRegistration.getRegistrationPeriodId())
                .student(studentInfo)
                .instructorDetailAssignments(instructorDetailAssignments)
                .topic(topicInfo)
                .assignedDate(studentRegistration.getAssignedDate())
                .endedDate(studentRegistration.getEndedDate())
                .status(studentRegistration.getStatus())
                .build();
    }

    public StudentRegistrationDetailResponse buildStudentRegistrationDetailResponse(StudentRegistration registration) {
        try {
            StudentInfoResponse studentInfo = getStudentInfoById(registration.getStudentId());
            if (studentInfo == null) {
                log.warn("[BUILD-REGISTRATION-DETAIL] Student info not found for studentId={}", registration.getStudentId());
                return null;
            }
            
            String topicNameVi = null;
            String topicNameEn = null;
            if (registration.getTopicId() != null) {
                Optional<Topic> topicOpt = topicRepository.findById(registration.getTopicId());
                if (topicOpt.isPresent()) {
                    Topic topic = topicOpt.get();
                    topicNameVi = topic.getTitle();
                    topicNameEn = topic.getTitleEn();
                }
            }
            
            List<InstructorAssignmentInfo> instructors = new ArrayList<>();
            if (registration.getInstructorAssignmentIds() != null && !registration.getInstructorAssignmentIds().isEmpty()) {
                instructors = instructorAssignmentRepository.findAllById(registration.getInstructorAssignmentIds())
                        .stream()
                        .map(assignment -> {
                            InstructorInfoResponse instructorInfo = getInstructorInfoById(assignment.getSupervisorId());
                            if (instructorInfo == null) {
                                log.warn("[BUILD-REGISTRATION-DETAIL] Instructor info not found for supervisorId={}", assignment.getSupervisorId());
                                return null;
                            }
                            return InstructorAssignmentInfo.builder()
                                    .instructorName(instructorInfo.getFullName())
                                    .mode(assignment.getMode() != null ? assignment.getMode().toString() : null)
                                    .build();
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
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
                    .topicNameVi(topicNameVi)
                    .topicNameEn(topicNameEn)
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
