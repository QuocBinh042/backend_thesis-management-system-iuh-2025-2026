package vn.fit.iuh.thesis_service.services.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.services.committee.CommitteeService;
import vn.iuh.grpc.CommitteeMembersRequest;
import vn.iuh.grpc.CommitteeMembersResponse;
import vn.iuh.grpc.CommitteeServiceGrpc;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeGrpcService.java
 * @date 8/12/2025 9:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@GrpcService
@Service
@RequiredArgsConstructor
@Slf4j
public class CommitteeGrpcService extends CommitteeServiceGrpc.CommitteeServiceImplBase {
    private final CommitteeService committeeService;

    @Override
    public void getCommitteeMembers(CommitteeMembersRequest request, StreamObserver<CommitteeMembersResponse> responseObserver) {
        try {
            log.info("Getting committee members for committee: {}", request.getCommitteeId());
            
            List<String> memberIds = committeeService.getCommitteeMembers(request.getCommitteeId())
                    .stream()
                    .map(member -> member.getMemberId())
                    .toList();

            CommitteeMembersResponse response = CommitteeMembersResponse.newBuilder()
                    .addAllMemberIds(memberIds)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
            log.info("Successfully returned {} members for committee: {}", memberIds.size(), request.getCommitteeId());
        } catch (Exception e) {
            log.error("Error getting committee members for committee {}: {}", request.getCommitteeId(), e.getMessage());
            responseObserver.onError(e);
        }
    }
}
