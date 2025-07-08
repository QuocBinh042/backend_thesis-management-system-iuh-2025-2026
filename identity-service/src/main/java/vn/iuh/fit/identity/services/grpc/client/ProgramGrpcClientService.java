package vn.iuh.fit.identity.services.grpc.client;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.grpc.ProgramByIdRequest;
import vn.iuh.grpc.ProgramByIdResponse;
import vn.iuh.grpc.ProgramServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramGrpcClientService.java
 * @date 7/8/2025 1:58 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class ProgramGrpcClientService {

    @GrpcClient("thesis-service")
    private ProgramServiceGrpc.ProgramServiceStub programServiceStub;

    public Mono<ProgramByIdResponse> findProgramById(String programId) {
        return Mono.create(sink -> {
            ProgramByIdRequest request = ProgramByIdRequest.newBuilder()
                    .setId(programId)
                    .build();

            programServiceStub.findProgramById(request, new StreamObserver<>() {
                @Override
                public void onNext(ProgramByIdResponse response) {
                    ProgramByIdResponse program = ProgramByIdResponse.newBuilder()
                            .setId(response.getId())
                            .setName(response.getName())
                            .setDescription(response.getDescription())
                            .build();
                    sink.success(program);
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

