package vn.fit.iuh.thesis_service.services.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.fit.iuh.thesis_service.dtos.request.academic.FacultyFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.FacultyFindByNameResponse;
import vn.fit.iuh.thesis_service.services.academic.FacultyService;
import vn.iuh.grpc.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultieGrpcServer.java
 * @date 6/17/2025 12:52 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@GrpcService
@RequiredArgsConstructor
public class FacultiesGrpcServer extends FacultyServiceGrpc.FacultyServiceImplBase {
    private final FacultyService facultyService;

    @Override
    public void findByName(FacultyRequest request, StreamObserver<FacultyResponse> responseObserver) {
        FacultyFindByNameRequest findByNameRequest = FacultyFindByNameRequest.builder()
                .name(request.getName())
                .build();

        try {
            FacultyFindByNameResponse res = facultyService.findByName(findByNameRequest);
            FacultyResponse response = FacultyResponse.newBuilder()
                    .setId(res.getId())
                    .setName(res.getName())
                    .setCode(res.getCode())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void findById(FacultyFindByIdRequest request, StreamObserver<FacultyFindByIdResponse> responseObserver) {
        try {
            vn.fit.iuh.thesis_service.dtos.response.academic.FacultyResponse res = facultyService.findById(request.getId());
            FacultyFindByIdResponse response = FacultyFindByIdResponse.newBuilder()
                    .setId(res.getId())
                    .setName(res.getName())
                    .setCode(res.getCode())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }
}
