package vn.fit.iuh.thesis_service.services.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.fit.iuh.thesis_service.services.academic.ProgramService;
import vn.iuh.grpc.ProgramByIdRequest;
import vn.iuh.grpc.ProgramByIdResponse;
import vn.iuh.grpc.ProgramServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramGrpcServer.java
 * @date 7/8/2025 1:49 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@GrpcService
@RequiredArgsConstructor
public class ProgramGrpcServer extends ProgramServiceGrpc.ProgramServiceImplBase {
    private final ProgramService programService;

    @Override
    public void findProgramById(ProgramByIdRequest request, StreamObserver<ProgramByIdResponse> responseObserver) {
        try {
            var program = programService.findById(request.getId());
            ProgramByIdResponse response = ProgramByIdResponse.newBuilder()
                    .setId(program.getId())
                    .setName(program.getName())
                    .setDescription(program.getDescription())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(io.grpc.Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }
}
