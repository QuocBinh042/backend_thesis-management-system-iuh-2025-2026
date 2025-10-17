package vn.fit.iuh.thesis_service.services.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.fit.iuh.thesis_service.dtos.response.academic.ProgramVersionResponse;
import vn.fit.iuh.thesis_service.services.academic.ProgramVersionService;
import vn.iuh.grpc.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionGrpcServer.java
 * @date 7/8/2025 2:22 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class ProgramVersionGrpcServer extends ProgramVersionServiceGrpc.ProgramVersionServiceImplBase {
    private final ProgramVersionService programVersionService;

    @Override
    public void findProgramVersionById(ProgramVersionByIdRequest request, StreamObserver<ProgramVersionByIdResponse> responseObserver) {
        try {
            String id = request.getId();
            log.info("Received request to find program version by id: {}", id);
            ProgramVersionResponse programVersionResponse = programVersionService.findById(id);

            var grpcTrack = MasterTrack.valueOf(programVersionResponse.getTrack().name());
            var grpcDegreeLevel = DegreeLevel.valueOf(programVersionResponse.getDegreeLevel().name());
            log.info("Find program version by id: {}", id);
            log.info("Find program version by id: {}", programVersionResponse);
            log.info("Find program version by id: {}", grpcDegreeLevel);
            log.info("Find program version by id: {}", grpcTrack);

            ProgramVersionByIdResponse.Builder responseBuilder = ProgramVersionByIdResponse.newBuilder()
                    .setId(programVersionResponse.getId())
                    .setName(programVersionResponse.getName())
                    .setProgramName(programVersionResponse.getProgramName())
                    .setTrack(grpcTrack)
                    .setDegreeLevel(grpcDegreeLevel)
                    .setActive(programVersionResponse.isActive());

            // TODO: Add guidance values after proto file is generated
            // if (programVersionResponse.getGuidanceValues() != null) {
            //     for (var entry : programVersionResponse.getGuidanceValues().entrySet()) {
            //         vn.iuh.grpc.GuidanceValue guidanceValue = vn.iuh.grpc.GuidanceValue.newBuilder()
            //                 .setValue(entry.getValue().getValue())
            //                 .setLabel(entry.getValue().getLabel())
            //                 .build();
            //         responseBuilder.putGuidanceValues(entry.getKey().name(), guidanceValue);
            //     }
            // }

            ProgramVersionByIdResponse response = responseBuilder.build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription("Lỗi khi lấy thông tin phiên bản chương trình: " + e.getMessage())
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
}
