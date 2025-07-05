package vn.fit.iuh.thesis_service.utils;

import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file UserContextUtil.java
 * @date 7/1/2025 10:54 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Component
public class UserContextUtil {

    private final StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

    /**
     * Spring/Grpc-starter sẽ tự tạo stub & inject qua constructor.
     *
     * @param studentServiceBlockingStub gRPC stub tới identity-service
     */
    public UserContextUtil(
            @GrpcClient("identity-service")
            StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub) {
        this.studentServiceBlockingStub = studentServiceBlockingStub;
    }

    public String getCurrentUserFacultyId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {

            // 1️⃣ Lấy trực tiếp claim facultyId nếu có
            Object facultyIdClaim = jwtAuth.getToken().getClaim("facultyId");
            if (facultyIdClaim != null && !facultyIdClaim.toString().isBlank()) {
                return facultyIdClaim.toString();
            }

            // 2️⃣ Fallback: dùng sub gọi gRPC
            String sub = jwtAuth.getToken().getSubject();
            Assert.notNull(sub, "JWT subject (user id) must not be null");

            FetcherUserByIdRequest grpcReq = FetcherUserByIdRequest.newBuilder()
                    .setId(sub)
                    .build();
            FetcherUserByIdResponse grpcResp = studentServiceBlockingStub.fetcherUserById(grpcReq);
            return grpcResp.getFacultyId();
        }
        return null;
    }
}