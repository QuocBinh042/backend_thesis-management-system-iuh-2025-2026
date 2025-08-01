package vn.fit.iuh.thesis_service.services.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.fit.iuh.thesis_service.dtos.response.academic.MajorResponse;
import vn.fit.iuh.thesis_service.services.academic.MajorService;
import vn.iuh.grpc.MajorByIdRequest;
import vn.iuh.grpc.MajorByIdResponse;
import vn.iuh.grpc.MajorServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajorGrpcServer.java
 * @date 7/8/2025 2:45 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@GrpcService
@RequiredArgsConstructor
public class MajorGrpcServer extends MajorServiceGrpc.MajorServiceImplBase {
    private final MajorService majorService;

    @Override
    public void findMajorById(MajorByIdRequest request, StreamObserver<MajorByIdResponse> responseObserver) {
        try {

            MajorResponse majorResponse = majorService.findById(request.getId());

            MajorByIdResponse response = MajorByIdResponse.newBuilder()
                    .setId(majorResponse.getId())
                    .setCode(majorResponse.getCode())
                    .setName(majorResponse.getName())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }
}
