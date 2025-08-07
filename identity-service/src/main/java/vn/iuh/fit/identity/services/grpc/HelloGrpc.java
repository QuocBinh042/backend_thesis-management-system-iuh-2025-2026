package vn.iuh.fit.identity.services.grpc;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.iuh.grpc.HelloRequest;
import vn.iuh.grpc.HelloResponse;
import vn.iuh.grpc.HelloServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file HelloGrpc.java
 * @date 6/16/2025 11:44 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@GrpcService
@Slf4j
public class HelloGrpc extends HelloServiceGrpc.HelloServiceImplBase {

    @Override
    public void sayHello(HelloRequest request, StreamObserver<HelloResponse> responseObserver) {
        String name = request.getName();
        String message = "Hello, " + name + "!";
        log.info("Received request identity-service: " + message);
        vn.iuh.grpc.HelloResponse response = vn.iuh.grpc.HelloResponse.newBuilder()
                .setMessage(message)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
