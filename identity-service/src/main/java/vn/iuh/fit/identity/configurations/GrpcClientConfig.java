package vn.iuh.fit.identity.configurations;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vn.iuh.fit.file.proto.FileServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file GrpcClientConfig.java
 * @date 5/29/2025 5:05 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Configuration
public class GrpcClientConfig {
    @Bean
    public ManagedChannel fileChannel() {
        return ManagedChannelBuilder
                .forAddress("localhost", 6566)
                .usePlaintext()
                .build();
    }
    @Bean
    public FileServiceGrpc.FileServiceBlockingStub fileServiceBlockingStub(ManagedChannel fileChannel) {
        return FileServiceGrpc.newBlockingStub(fileChannel);
    }
}

