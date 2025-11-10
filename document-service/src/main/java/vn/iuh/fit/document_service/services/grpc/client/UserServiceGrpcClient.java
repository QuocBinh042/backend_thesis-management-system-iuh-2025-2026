package vn.iuh.fit.document_service.services.grpc.client;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.SearchUsersRequest;
import vn.iuh.grpc.SearchUsersResponse;
import vn.iuh.grpc.StudentServiceGrpc;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceGrpcClient {
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

    public FetcherUserByIdResponse getUserById(FetcherUserByIdRequest request) {
        log.info("Sending gRPC request to Identity Service to get user by ID: {}", request.getId());
        FetcherUserByIdResponse response = studentServiceBlockingStub.fetcherUserById(request);
        log.info("Received gRPC response from Identity Service for user ID: {}", request.getId());
        return response;
    }

    public SearchUsersResponse searchUsers(SearchUsersRequest request) {
        log.info("Searching users via gRPC keyword='{}', page={}, size={}",
                request.getKeyword(), request.getPage(), request.getSize());
        return studentServiceBlockingStub.searchUsers(request);
    }
}