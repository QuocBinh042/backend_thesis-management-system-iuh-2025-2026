package vn.iuh.fit.identity.services.grpc.server;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import reactor.core.publisher.Mono;

import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;
import vn.iuh.fit.identity.constants.MasterTrack;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.domain.response.ResUserByEmailDTO;
import vn.iuh.fit.identity.services.UserService;
import vn.iuh.fit.identity.services.grpc.UserGrpcMapper;
import vn.iuh.grpc.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentGrpcServer.java
 * @date 6/17/2025 12:11 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City
 *            (IUH). All rights reserved.
 * @since 1.0
 */

@RequiredArgsConstructor
@Slf4j
@GrpcService
public class StudentGrpcServer extends StudentServiceGrpc.StudentServiceImplBase {
    private final UserService userService;
    private final UserGrpcMapper mapper;

    @Override
    public void saveStudent(StudentRequest request, StreamObserver<StudentResponse> responseObserver) {

        request.getMasterTrack();
        ReqCreateUserDto reqDto = ReqCreateUserDto.builder()
                .username(request.getUsername())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .dateOfBirth(LocalDate.parse(request.getDateOfBirth()))
                .gender(request.getGender())
                .masterTrack(!request.getMasterTrack().isEmpty() ? MasterTrack.valueOf(request.getMasterTrack()) : null)
                .build();

        userService.saveStudent(reqDto)
                .map(resCreateUserDto -> StudentResponse.newBuilder()
                        .setId(resCreateUserDto.getId())
                        .setUsername(resCreateUserDto.getUsername())
                        .setFullName(resCreateUserDto.getFullName())
                        .setEmail(resCreateUserDto.getEmail())
                        .setDateOfBirth(resCreateUserDto.getDateOfBirth().toString())
                        .setMasterTrack(
                                resCreateUserDto.getMasterTrack() != null ? resCreateUserDto.getMasterTrack().name()
                                        : "")
                        // .setGender("Nam".equalsIgnoreCase(resCreateUserDto.getGender()))
                        // .setProgram(resCreateUserDto.getProgram().name())
                        .build())
                .doOnNext(response -> {
                    log.info("Sending response: {}", response);
                    responseObserver.onNext(response);
                })
                .doOnError(e -> {
                    log.error("Error saving student", e);
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to save student")
                            .withCause(e)
                            .asRuntimeException());
                })
                .doOnTerminate(responseObserver::onCompleted)
                .subscribe();
    }

    @Override
    public void checkUsersExist(CheckUsersExistRequest request,
            StreamObserver<CheckUsersExistResponse> responseObserver) {
        List<String> userIds = request.getUserIdsList();
        log.info("Received gRPC request to check {} user IDs", userIds.size());

        userService.findExistingUserIds(userIds)
                .map(existingIds -> {
                    log.info("Found {} existing user IDs", existingIds.size());
                    return CheckUsersExistResponse.newBuilder()
                            .addAllExistingUserIds(existingIds)
                            .build();
                })
                .subscribe(
                        response -> {
                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                        },
                        error -> {
                            log.error("Error checking user existence", error);
                            responseObserver.onError(Status.INTERNAL
                                    .withDescription("Failed to check user existence")
                                    .withCause(error)
                                    .asRuntimeException());
                        });
    }

    @Override
    public void getUserById(GetUserByIdRequest request, StreamObserver<GetUserByIdResponse> responseObserver) {
        userService.findById(request.getUserId())
                .map(u -> {
                    GetUserByIdResponse.Builder builder = GetUserByIdResponse.newBuilder()
                            .setId(u.getId())
                            .setUsername(u.getUsername())
                            .setFullName(u.getFullName())
                            .setEmail(u.getEmail())
                            .setOrganization(u.getOrganization() != null ? u.getOrganization() : "")
                            .setPosition(u.getPosition() != null ? u.getPosition() : "")
                            .setPhoneNumber(u.getPhoneNumber() != null ? u.getPhoneNumber() : "")
                            .setFacultyName(u.getFacultyName() != null ? u.getFacultyName() : "")
                            .setFacultyCode(u.getFacultyCode() != null ? u.getFacultyCode() : "")
                            .setIsInternal(Boolean.TRUE.equals(u.getIsInternal()));

                    if (u.getDegrees() != null) {
                        builder.addAllDegrees(
                                u.getDegrees().stream()
                                        .map(Enum::name)
                                        .toList());
                    }

                    return builder.build();
                })
                .doOnNext(responseObserver::onNext)
                .doOnNext(r -> responseObserver.onCompleted())
                .doOnError(e -> responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("User not found: " + e.getMessage())
                                .asRuntimeException()))
                .subscribe();
    }

    @Override
    public void getUserByIdAnyRole(GetUserByIdRequest request,
            StreamObserver<FetcherUserByIdResponse> responseObserver) {
        userService.findByIdAnyRole(request.getUserId())
                .map(u -> {
                    FetcherUserByIdResponse.Builder builder = FetcherUserByIdResponse.newBuilder()
                            .setId(u.getId())
                            .setUsername(u.getUsername())
                            .setFullName(u.getFullName())
                            .setClassGroupId(u.getClassGroupId() != null ? u.getClassGroupId() : "")
                            .setGender(u.getGender() != null ? u.getGender() : false)
                            .setDateOfBirth(u.getDateOfBirth() != null ? u.getDateOfBirth().toString() : "")
                            .setEmail(u.getEmail() != null ? u.getEmail() : "")
                            .setOrganization(u.getOrganization() != null ? u.getOrganization() : "")
                            .setPosition(u.getPosition() != null ? u.getPosition() : "")
                            .setFacultyName(u.getFacultyName() != null ? u.getFacultyName() : "")
                            .setMajorId(u.getMajorId() != null ? u.getMajorId() : "")
                            .setIsInternal(u.getIsInternal() != null ? u.getIsInternal() : false);

                    if (u.getDegrees() != null) {
                        builder.addAllDegrees(
                                u.getDegrees().stream()
                                        .map(Enum::name)
                                        .toList());
                    }
                    return builder.build();
                })
                .doOnNext(responseObserver::onNext)
                .doOnNext(r -> responseObserver.onCompleted())
                .doOnError(e -> responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("User not found: " + e.getMessage())
                                .asRuntimeException()))
                .subscribe();
    }

    @Override
    public void fetcherUserById(FetcherUserByIdRequest request,
            StreamObserver<FetcherUserByIdResponse> responseObserver) {
        String id = request.getId();

        userService.getUserById(id)
                .map(mapper::toGrpcUserByIdResponse)
                .subscribe(
                        responseObserver::onNext,
                        error -> {
                            log.error("Lỗi khi gọi getUserById qua gRPC", error);
                            responseObserver
                                    .onError(Status.INTERNAL.withDescription(error.getMessage()).asRuntimeException());
                        },
                        responseObserver::onCompleted);
    }

    @Override
    public void incrementInstructorStudentCount(IncrementInstructorStudentCountRequest request,
            StreamObserver<IncrementInstructorStudentCountResponse> responseObserver) {
        userService
                .incrementInstructorStudentCount(request.getInstructorId(), request.getAddValue(),
                        request.getIsDoctoral())
                .subscribe(success -> {
                    responseObserver
                            .onNext(IncrementInstructorStudentCountResponse.newBuilder().setSuccess(success).build());
                    responseObserver.onCompleted();
                }, error -> {
                    responseObserver
                            .onNext(IncrementInstructorStudentCountResponse.newBuilder().setSuccess(false).build());
                    responseObserver.onCompleted();
                });
    }

    @Override
    public void checkUsersExistByCohortId(CheckUsersExistByCohortIdRequest request,
            StreamObserver<CheckUsersExistByCohortIdResponse> responseObserver) {
        log.info("Checking users exist by cohortId: {}", request.getCohortId());

        userService.checkUsersExistByCohortId(request.getCohortId())
                .subscribe(exists -> {
                    responseObserver.onNext(CheckUsersExistByCohortIdResponse.newBuilder().setExists(exists).build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error checking users by cohortId: {}", error.getMessage());
                    responseObserver.onNext(CheckUsersExistByCohortIdResponse.newBuilder().setExists(false).build());
                    responseObserver.onCompleted();
                });
    }

    @Override
    public void checkUsersExistByMajorId(CheckUsersExistByMajorIdRequest request,
            StreamObserver<CheckUsersExistByMajorIdResponse> responseObserver) {
        log.info("Checking users exist by majorId: {}", request.getMajorId());

        userService.checkUsersExistByMajorId(request.getMajorId())
                .subscribe(exists -> {
                    responseObserver.onNext(CheckUsersExistByMajorIdResponse.newBuilder().setExists(exists).build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error checking users by majorId: {}", error.getMessage());
                    responseObserver.onNext(CheckUsersExistByMajorIdResponse.newBuilder().setExists(false).build());
                    responseObserver.onCompleted();
                });
    }

    @Override
    public void checkUsersExistByFacultyId(CheckUsersExistByFacultyIdRequest request,
            StreamObserver<CheckUsersExistByFacultyIdResponse> responseObserver) {
        log.info("Checking users exist by facultyId: {}", request.getFacultyId());

        userService.checkUsersExistByFacultyId(request.getFacultyId())
                .subscribe(exists -> {
                    responseObserver.onNext(CheckUsersExistByFacultyIdResponse.newBuilder().setExists(exists).build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error checking users by facultyId: {}", error.getMessage());
                    responseObserver.onNext(CheckUsersExistByFacultyIdResponse.newBuilder().setExists(false).build());
                    responseObserver.onCompleted();
                });
    }

    @Override
    public void getStudentsByCohortAndMajor(GetStudentsByCohortAndMajorRequest request,
            StreamObserver<GetStudentsByCohortAndMajorResponse> responseObserver) {
        log.info("Getting student IDs by cohortId={}, majorId={}", request.getCohortId(), request.getMajorId());

        userService.getStudentIdsByCohortAndMajor(request.getCohortId(), request.getMajorId())
                .subscribe(studentIds -> {
                    responseObserver.onNext(
                            GetStudentsByCohortAndMajorResponse.newBuilder()
                                    .addAllStudentIds(studentIds)
                                    .build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error getting students by cohort and major: {}", error.getMessage());
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to get students")
                            .withCause(error)
                            .asRuntimeException());
                });
    }

    @Override
    public void getStudentsByFaculty(GetStudentsByFacultyRequest request,
            StreamObserver<GetStudentsByFacultyResponse> responseObserver) {
        log.info("Getting student IDs by facultyId={}", request.getFacultyId());
        userService.getStudentIdsByFaculty(request.getFacultyId())
                .subscribe(studentIds -> {
                    responseObserver.onNext(
                            GetStudentsByFacultyResponse.newBuilder()
                                    .addAllStudentIds(studentIds)
                                    .build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error getting students by facultyId={}: {}", request.getFacultyId(), error.getMessage());
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to get students by faculty")
                            .withCause(error)
                            .asRuntimeException());
                });
    }

    @Override
    public void getStudentsByMajor(GetStudentsByMajorRequest request,
            StreamObserver<GetStudentsByMajorResponse> responseObserver) {
        log.info("Getting student IDs by majorId={}", request.getMajorId());
        userService.getStudentIdsByMajor(request.getMajorId())
                .subscribe(studentIds -> {
                    responseObserver.onNext(
                            GetStudentsByMajorResponse.newBuilder()
                                    .addAllStudentIds(studentIds)
                                    .build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error getting students by majorId={}: {}", request.getMajorId(), error.getMessage());
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to get students by major")
                            .withCause(error)
                            .asRuntimeException());
                });
    }

    @Override
    public void getStudentsByCohort(GetStudentsByCohortRequest request,
            StreamObserver<GetStudentsByCohortResponse> responseObserver) {
        log.info("Getting student IDs by cohortId={}", request.getCohortId());
        userService.getStudentIdsByCohort(request.getCohortId())
                .subscribe(studentIds -> {
                    responseObserver.onNext(
                            GetStudentsByCohortResponse.newBuilder()
                                    .addAllStudentIds(studentIds)
                                    .build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error getting students by cohortId={}: {}", request.getCohortId(), error.getMessage());
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to get students by cohort")
                            .withCause(error)
                            .asRuntimeException());
                });
    }

    @Override
    public void getStudentsByClassGroup(GetStudentsByClassGroupRequest request,
            StreamObserver<GetStudentsByClassGroupResponse> responseObserver) {
        log.info("Getting student IDs by classGroupId={}", request.getClassGroupId());
        userService.getStudentIdsByClassGroup(request.getClassGroupId())
                .subscribe(studentIds -> {
                    responseObserver.onNext(
                            GetStudentsByClassGroupResponse.newBuilder()
                                    .addAllStudentIds(studentIds)
                                    .build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error getting students by classGroupId={}: {}", request.getClassGroupId(), error.getMessage());
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to get students by class group")
                            .withCause(error)
                            .asRuntimeException());
                });
    }

    @Override
    public void getAllStudents(GetAllStudentsRequest request, StreamObserver<GetAllStudentsResponse> responseObserver) {
        log.info("Getting all student IDs");
        userService.getAllStudentIds()
                .subscribe(studentIds -> {
                    responseObserver.onNext(
                            GetAllStudentsResponse.newBuilder()
                                    .addAllStudentIds(studentIds)
                                    .build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error getting all students: {}", error.getMessage());
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to get all students")
                            .withCause(error)
                            .asRuntimeException());
                });
    }

    @Override
    public void getStudentsByDegreeLevel(GetStudentsByDegreeLevelRequest request,
            StreamObserver<GetStudentsByDegreeLevelResponse> responseObserver) {
        log.info("Getting student IDs by degreeLevel={}", request.getDegreeLevel());
        userService.getStudentIdsByDegreeLevel(request.getDegreeLevel())
                .subscribe(studentIds -> {
                    responseObserver.onNext(
                            GetStudentsByDegreeLevelResponse.newBuilder()
                                    .addAllStudentIds(studentIds)
                                    .build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error getting students by degreeLevel={}: {}", request.getDegreeLevel(), error.getMessage());
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to get students by degree level")
                            .withCause(error)
                            .asRuntimeException());
                });
    }

    @Override
    public void getStudentsByMasterTrack(GetStudentsByMasterTrackRequest request,
            StreamObserver<GetStudentsByMasterTrackResponse> responseObserver) {
        log.info("Getting student IDs by masterTrack={}", request.getMasterTrack());
        userService.getStudentIdsByMasterTrack(request.getMasterTrack())
                .subscribe(studentIds -> {
                    responseObserver.onNext(
                            GetStudentsByMasterTrackResponse.newBuilder()
                                    .addAllStudentIds(studentIds)
                                    .build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error getting students by masterTrack={}: {}", request.getMasterTrack(), error.getMessage());
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to get students by master track")
                            .withCause(error)
                            .asRuntimeException());
                });
    }

    @Override
    public void getStudentsByDegreeLevelAndMasterTrack(GetStudentsByDegreeLevelAndMasterTrackRequest request,
            StreamObserver<GetStudentsByDegreeLevelAndMasterTrackResponse> responseObserver) {
        log.info("Getting student IDs by degreeLevel={}, masterTrack={}", request.getDegreeLevel(), request.getMasterTrack());
        userService.getStudentIdsByDegreeLevelAndMasterTrack(request.getDegreeLevel(), request.getMasterTrack())
                .subscribe(studentIds -> {
                    responseObserver.onNext(
                            GetStudentsByDegreeLevelAndMasterTrackResponse.newBuilder()
                                    .addAllStudentIds(studentIds)
                                    .build());
                    responseObserver.onCompleted();
                }, error -> {
                    log.error("Error getting students by degreeLevel={}, masterTrack={}: {}", 
                            request.getDegreeLevel(), request.getMasterTrack(), error.getMessage());
                    responseObserver.onError(Status.INTERNAL
                            .withDescription("Failed to get students by degree level and master track")
                            .withCause(error)
                            .asRuntimeException());
                });
    }

    @Override
    public void searchUsers(SearchUsersRequest request, StreamObserver<SearchUsersResponse> responseObserver) {
        final io.grpc.Context ctx = io.grpc.Context.current();

        final String rawEmail = request.getEmail() == null ? "" : request.getEmail().trim();
        if (rawEmail.isEmpty()) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT.withDescription("email is required").asRuntimeException());
            return;
        }

        Duration timeout = Duration.ofSeconds(3);
        io.grpc.Deadline deadline = ctx.getDeadline();
        if (deadline != null) {
            long remainingMillis = deadline.timeRemaining(TimeUnit.MILLISECONDS);
            if (remainingMillis > 0) {
                timeout = Duration.ofMillis(remainingMillis);
            }
        }

        log.info("Searching users via gRPC email='{}'", rawEmail);

        userService.findByEmail(rawEmail)
                .timeout(timeout)
                .map(dto -> SearchUsersResponse.newBuilder()
                        .addUsers(UserSummary.newBuilder()
                                .setId(dto.getId())
                                .setUsername(nullToEmpty(dto.getUsername()))
                                .setFullName(nullToEmpty(dto.getFullName()))
                                .setEmail(nullToEmpty(dto.getEmail()))
                                .build())
                        .build())
                .switchIfEmpty(Mono.just(SearchUsersResponse.getDefaultInstance()))
                .doOnSuccess(r -> log.debug("Search users success for email='{}'", rawEmail))
                .doOnError(e -> log.error("Search users failed for email={}", rawEmail, e))
                .subscribe(
                        response -> {
                            if (!ctx.isCancelled()) {
                                responseObserver.onNext(response);
                                responseObserver.onCompleted();
                            }
                        },
                        error -> {
                            if (!ctx.isCancelled()) {
                                Status status = (error instanceof java.util.concurrent.TimeoutException)
                                        ? Status.DEADLINE_EXCEEDED.withDescription("search timeout")
                                        : Status.INTERNAL.withDescription("search failed").withCause(error);
                                responseObserver.onError(status.asRuntimeException());
                            }
                        });
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

}
