package vn.fit.iuh.thesis_service.utils;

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
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthToken) {

            Object facultyIdClaim = jwtAuthToken.getToken().getClaim("facultyId");
            if (facultyIdClaim != null && !facultyIdClaim.toString().isBlank()) {
                return facultyIdClaim.toString();
            }

            String userId = jwtAuthToken.getToken().getSubject();
            Assert.notNull(userId, "JWT subject (user id) must not be null");

            FetcherUserByIdRequest request = FetcherUserByIdRequest.newBuilder()
                    .setId(userId)
                    .build();
            FetcherUserByIdResponse response = studentServiceBlockingStub.fetcherUserById(request);
            return response.getFacultyId();
        }
        return null;
    }

    public FetcherUserByIdResponse getCurrentUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthToken) {
            String userId = jwtAuthToken.getToken().getSubject();
            Assert.notNull(userId, "JWT subject (user id) must not be null");

            FetcherUserByIdRequest request = FetcherUserByIdRequest.newBuilder()
                    .setId(userId)
                    .build();
            return studentServiceBlockingStub.fetcherUserById(request);
        }
        return null;
    }

    public String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthToken) {
            return jwtAuthToken.getToken().getSubject();
        }
        return null;
    }
}