package vn.fit.iuh.thesis_service.services.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.fit.iuh.thesis_service.dtos.request.academic.CohortFindByNameRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.CohortFindByNameResponse;
import vn.fit.iuh.thesis_service.services.academic.CohortService;
import vn.iuh.grpc.*;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortGrpcServer.java
 * @date 6/17/2025 1:19 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@GrpcService
@RequiredArgsConstructor
public class CohortGrpcServer extends CohortServiceGrpc.CohortServiceImplBase {
    private final CohortService cohortService;

    @Override
    public void findByName(CohortRequest request, StreamObserver<CohortResponse> responseObserver) {
        CohortFindByNameRequest cohortFindByNameRequest = CohortFindByNameRequest.builder()
                .name(request.getName())
                .build();

        try {
            List<CohortFindByNameResponse> cohortResponses = cohortService.findByName(cohortFindByNameRequest);
            for (CohortFindByNameResponse cohortResponse : cohortResponses) {
                CohortResponse.Builder responseBuilder = CohortResponse.newBuilder()
                        .setId(cohortResponse.getId())
                        .setName(cohortResponse.getName())
                        .setIntakeYear(cohortResponse.getIntakeYear())
                        .setGraduationYear(cohortResponse.getGraduationYear());
                responseObserver.onNext(responseBuilder.build());
            }
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(io.grpc.Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void findById(CohortFindByIdRequest request, StreamObserver<CohortFindByIdResponse> responseObserver) {
        try {
            vn.fit.iuh.thesis_service.dtos.response.academic.CohortResponse cohortResponse = cohortService.findById(request.getId());
            CohortFindByIdResponse.Builder responseBuilder = CohortFindByIdResponse.newBuilder()
                    .setId(cohortResponse.getId())
                    .setName(cohortResponse.getName())
                    .setIntakeYear(cohortResponse.getIntakeYear())
                    .setProgramVersionId(cohortResponse.getProgramVersionId())
                    .setGraduationYear(cohortResponse.getGraduationYear());
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(io.grpc.Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }
}
