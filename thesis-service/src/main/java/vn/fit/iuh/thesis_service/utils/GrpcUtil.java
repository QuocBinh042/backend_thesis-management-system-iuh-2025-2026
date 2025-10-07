package vn.fit.iuh.thesis_service.utils;

import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import vn.iuh.grpc.IncrementSupervisorStudentCountRequest;
import vn.iuh.grpc.StudentServiceGrpc;

/**
 * Utility class for gRPC operations.
 *
 * @author IUH Software Development Team
 * @version 1.0
 * @file GrpcUtil.java
 * @date 7/1/2025 11:31 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Component
public class GrpcUtil {

    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClient;

    public void incrementSupervisorStudentCount(String supervisorId, double addValue, boolean isDoctoral) {
        log.debug("[INCREMENT-COUNT] supervisorId={}, addValue={}, isDoctoral={}", supervisorId, addValue, isDoctoral);

        IncrementSupervisorStudentCountRequest request = IncrementSupervisorStudentCountRequest.newBuilder()
                .setSupervisorId(supervisorId)
                .setAddValue(addValue)
                .setIsDoctoral(isDoctoral)
                .build();

        userGrpcClient.incrementSupervisorStudentCount(request);
    }
}
