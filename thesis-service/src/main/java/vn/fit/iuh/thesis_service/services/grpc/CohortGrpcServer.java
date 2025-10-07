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
                        .setGraduationYear(cohortResponse.getGraduationYear())
                        .setBatch(cohortResponse.getBatch());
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
                    .setGraduationYear(cohortResponse.getGraduationYear())
                    .setBatch(cohortResponse.getBatch());

            // Add program version info
            if (cohortResponse.getProgramVersionInfo() != null) {
                for (vn.fit.iuh.thesis_service.domain.academic.ProgramVersionInfo programVersionInfo : cohortResponse.getProgramVersionInfo()) {
                    ProgramVersionInfo.Builder programVersionInfoBuilder = ProgramVersionInfo.newBuilder()
                            .setProgramVersionId(programVersionInfo.getProgramVersionId());

                    // Add stage timings
                    if (programVersionInfo.getStageTimings() != null) {
                        for (java.util.Map.Entry<String, vn.fit.iuh.thesis_service.domain.academic.StageTiming> entry : programVersionInfo.getStageTimings().entrySet()) {
                            vn.fit.iuh.thesis_service.domain.academic.StageTiming stageTiming = entry.getValue();
                            StageTiming.Builder stageTimingBuilder = StageTiming.newBuilder()
                                    .setLabel(stageTiming.getLabel() != null ? stageTiming.getLabel() : "")
                                    .setStartDate(stageTiming.getStartDate() != null ? stageTiming.getStartDate().toString() : "")
                                    .setEndDate(stageTiming.getEndDate() != null ? stageTiming.getEndDate().toString() : "")
                                    .setNote(stageTiming.getNote() != null ? stageTiming.getNote() : "");

                            StageTimingEntry stageTimingEntry = StageTimingEntry.newBuilder()
                                    .setKey(entry.getKey())
                                    .setValue(stageTimingBuilder.build())
                                    .build();

                            programVersionInfoBuilder.addStageTimings(stageTimingEntry);
                        }
                    }

                    responseBuilder.addProgramVersionInfo(programVersionInfoBuilder.build());
                }
            }

            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
        } catch (RuntimeException e) {
            responseObserver.onError(io.grpc.Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }
}
