package vn.fit.iuh.thesis_service.utils;

import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import vn.iuh.grpc.IncrementInstructorStudentCountRequest;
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

    public void incrementInstructorStudentCount(String instructorId, double addValue, boolean isDoctoral) {
        log.debug("[INCREMENT-COUNT] instructorId={}, addValue={}, isDoctoral={}", instructorId, addValue, isDoctoral);

        IncrementInstructorStudentCountRequest request = IncrementInstructorStudentCountRequest.newBuilder()
                .setInstructorId(instructorId)
                .setAddValue(addValue)
                .setIsDoctoral(isDoctoral)
                .build();

        try {
            var response = userGrpcClient.incrementInstructorStudentCount(request);
            log.info("[INCREMENT-COUNT] Increment completed - instructorId={}, addValue={}, isDoctoral={}, success={}",
                    instructorId, addValue, isDoctoral, response.getSuccess());
            
            if (!response.getSuccess()) {
                log.error("[INCREMENT-COUNT] Increment returned false! instructorId={}, addValue={}, isDoctoral={}",
                        instructorId, addValue, isDoctoral);
                throw new RuntimeException("Failed to increment instructor student count - service returned false");
            }
        } catch (Exception e) {
            log.error("[INCREMENT-COUNT] Error during increment - instructorId={}, addValue={}, isDoctoral={}, error={}",
                    instructorId, addValue, isDoctoral, e.getMessage(), e);
            throw e;
        }
    }
}
