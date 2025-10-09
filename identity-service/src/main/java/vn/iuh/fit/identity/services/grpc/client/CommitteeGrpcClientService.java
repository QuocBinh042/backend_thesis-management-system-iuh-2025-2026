package vn.iuh.fit.identity.services.grpc.client;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.grpc.CommitteeMembersRequest;
import vn.iuh.grpc.CommitteeMembersResponse;
import vn.iuh.grpc.CommitteeServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeGrpcClientService.java
 * @date 8/12/2025 9:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CommitteeGrpcClientService {
    @GrpcClient("thesis-service")
    private CommitteeServiceGrpc.CommitteeServiceStub committeeServiceStub;

    public Mono<CommitteeMembersResponse> getCommitteeMembers(String committeeId) {
        return Mono.create(sink -> {
            CommitteeMembersRequest request = CommitteeMembersRequest.newBuilder()
                    .setCommitteeId(committeeId)
                    .build();

            log.info("Sending request to get committee members for committee: {}", committeeId);
            committeeServiceStub.getCommitteeMembers(request, new StreamObserver<CommitteeMembersResponse>() {
                @Override
                public void onNext(CommitteeMembersResponse response) {
                    sink.success(response);
                }

                @Override
                public void onError(Throwable t) {
                    log.error("Error getting committee members: {}", t.getMessage());
                    sink.error(t);
                }

                @Override
                public void onCompleted() {
                    // No action needed on completion
                }
            });
        });
    }
}
