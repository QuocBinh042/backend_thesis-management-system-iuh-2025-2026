package vn.fit.iuh.thesis_service.services.grpc;

import net.devh.boot.grpc.server.service.GrpcService;
import vn.iuh.grpc.HelloServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file HelloGrpc.java
 * @date 6/16/2025 7:42 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@GrpcService
public class HelloGrpc extends HelloServiceGrpc.HelloServiceImplBase {

    @Override
    public void sayHello(vn.iuh.grpc.HelloRequest request, io.grpc.stub.StreamObserver<vn.iuh.grpc.HelloResponse> responseObserver) {
        String name = request.getName();
        String message = "Hello, " + name + "!";
        System.out.println("Received request: " + message);

        vn.iuh.grpc.HelloResponse response = vn.iuh.grpc.HelloResponse.newBuilder()
                .setMessage(message)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
