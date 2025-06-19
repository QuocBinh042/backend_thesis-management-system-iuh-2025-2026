package vn.iuh.fit.file.services.grpc;

import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import vn.iuh.grpc.HelloRequest;
import vn.iuh.grpc.HelloResponse;
import vn.iuh.grpc.HelloServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file HelloGrpcClient.java
 * @date 6/16/2025 7:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
public class HelloGrpcClient {

    @GrpcClient("thesis-service")
    private HelloServiceGrpc.HelloServiceBlockingStub helloStub;

    public String sayHello(String name) {
        HelloRequest request = HelloRequest.newBuilder().setName(name).build();
        HelloResponse response = helloStub.sayHello(request);
        return response.getMessage();
    }
}
