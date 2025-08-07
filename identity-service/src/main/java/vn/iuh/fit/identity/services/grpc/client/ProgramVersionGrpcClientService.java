package vn.iuh.fit.identity.services.grpc.client;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.grpc.ProgramServiceGrpc;
import vn.iuh.grpc.ProgramVersionByIdResponse;
import vn.iuh.grpc.ProgramVersionServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramVersionGrpcClientService.java
 * @date 7/8/2025 2:26 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProgramVersionGrpcClientService {
    @GrpcClient("thesis-service")
    private ProgramVersionServiceGrpc.ProgramVersionServiceStub programVersionServiceStub;

    public Mono<ProgramVersionByIdResponse> findProgramVersionById(String programVersionId) {
        return Mono.create(sink -> {
            var request = vn.iuh.grpc.ProgramVersionByIdRequest.newBuilder()
                    .setId(programVersionId)
                    .build();

            log.info("Sending request to find program version by ID: {}", programVersionId);
            programVersionServiceStub.findProgramVersionById(request, new StreamObserver<ProgramVersionByIdResponse>() {
                @Override
                public void onNext(ProgramVersionByIdResponse response) {
                    sink.success(response);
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
