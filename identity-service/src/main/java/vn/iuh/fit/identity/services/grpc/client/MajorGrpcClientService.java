package vn.iuh.fit.identity.services.grpc.client;

import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.grpc.MajorByIdRequest;
import vn.iuh.grpc.MajorByIdResponse;
import vn.iuh.grpc.MajorServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file MajroGrpcClientService.java
 * @date 7/8/2025 2:49 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class MajorGrpcClientService {
    @GrpcClient("thesis-service")
    private MajorServiceGrpc.MajorServiceStub majorServiceStub;

    public Mono<MajorByIdResponse> findMajorById(String majorId) {
        return Mono.create(sink -> {
            MajorByIdRequest request = MajorByIdRequest.newBuilder()
                    .setId(majorId)
                    .build();

            majorServiceStub.findMajorById(request, new io.grpc.stub.StreamObserver<>() {
                @Override
                public void onNext(MajorByIdResponse response) {
                    MajorByIdResponse major = MajorByIdResponse.newBuilder()
                            .setId(response.getId())
                            .setName(response.getName())
                            .setCode(response.getCode())
                            .build();
                    sink.success(major);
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
