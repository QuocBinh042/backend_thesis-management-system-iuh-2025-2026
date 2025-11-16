package vn.iuh.fit.document_service.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class UserContextUtil {

    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

    public String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthToken) {
            return jwtAuthToken.getToken().getSubject();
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
            log.info("Getting user info via gRPC for user ID: {}", userId);
            FetcherUserByIdResponse response = studentServiceBlockingStub.fetcherUserById(request);
            log.info("Received user info for user ID: {}, roles: {}, cohortId: {}", userId, response.getRolesList(),
                    response.getCohortId());
            return response;
        }
        return null;
    }
}
