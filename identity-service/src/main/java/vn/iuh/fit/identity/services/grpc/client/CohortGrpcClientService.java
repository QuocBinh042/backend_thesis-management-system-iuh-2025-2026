package vn.iuh.fit.identity.services.grpc.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.grpc.CohortFindByIdRequest;
import vn.iuh.grpc.CohortFindByIdResponse;
import vn.iuh.grpc.CohortServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortGrpcClientService.java
 * @date 7/9/2025 1:15 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class CohortGrpcClientService {
    @GrpcClient("thesis-service")
    private CohortServiceGrpc.CohortServiceStub cohortServiceStub;

    public Mono<CohortFindByIdResponse> findCohortById(String cohortId) {
        return Mono.create(sink -> {
            CohortFindByIdRequest request = CohortFindByIdRequest.newBuilder()
                    .setId(cohortId)
                    .build();

            cohortServiceStub.findById(request, new io.grpc.stub.StreamObserver<>() {
                @Override
                public void onNext(CohortFindByIdResponse response) {
                    CohortFindByIdResponse.Builder cohortBuilder = CohortFindByIdResponse.newBuilder()
                            .setId(response.getId())
                            .setName(response.getName())
                            .setIntakeYear(response.getIntakeYear())
                            .setGraduationYear(response.getGraduationYear())
                            .setBatch(response.getBatch())
                            .setStatus(response.getStatus());

                    // Add program version info
                    cohortBuilder.addAllProgramVersionInfo(response.getProgramVersionInfoList());

                    sink.success(cohortBuilder.build());
                }

                @Override
                public void onError(Throwable t) {
                    sink.error(t);
                }

                @Override
                public void onCompleted() {
                    // No action needed on completion
                }
            });
        });
    }
}
