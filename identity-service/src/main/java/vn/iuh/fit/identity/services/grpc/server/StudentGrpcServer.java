package vn.iuh.fit.identity.services.grpc.server;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.iuh.fit.identity.constants.ProgramEnum;
import vn.iuh.fit.identity.domain.request.ReqCreateUserDto;
import vn.iuh.fit.identity.services.UserService;
import vn.iuh.grpc.StudentRequest;
import vn.iuh.grpc.StudentResponse;
import vn.iuh.grpc.StudentServiceGrpc;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentGrpcServer.java
 * @date 6/17/2025 12:11 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RequiredArgsConstructor
@Slf4j
@GrpcService
public class StudentGrpcServer extends StudentServiceGrpc.StudentServiceImplBase {
    private final UserService userService;

    @Override
    public void saveStudent(StudentRequest request, StreamObserver<StudentResponse> responseObserver) {

        ReqCreateUserDto reqDto = ReqCreateUserDto.builder()
                .username(request.getUsername())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .dateOfBirth(LocalDate.parse(request.getDateOfBirth()))
                .gender(request.getGender())
                .program(ProgramEnum.valueOf(request.getProgram()))
                .facultyName(request.getFacultyName())
                .cohortName(request.getCohort())
                .className(request.getClassName())
                .build();

        userService.saveStudent(reqDto)
                .map(resCreateUserDto -> StudentResponse.newBuilder()
                        .setId(resCreateUserDto.getId())
                        .setUsername(resCreateUserDto.getUsername())
                        .setFullName(resCreateUserDto.getFullName())
                        .setEmail(resCreateUserDto.getEmail())
                        .setDateOfBirth(resCreateUserDto.getDateOfBirth().toString())
                        .setGender(resCreateUserDto.getGender())
                        .setProgram(resCreateUserDto.getProgram().name())
                        .setFacultyName(resCreateUserDto.getFacultyName())
                        .setCohort(resCreateUserDto.getCohortName())
                        .setClassName(resCreateUserDto.getClassName())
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
}
