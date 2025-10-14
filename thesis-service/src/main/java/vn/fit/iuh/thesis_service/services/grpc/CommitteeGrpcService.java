package vn.fit.iuh.thesis_service.services.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.services.committee.CommitteeService;
import vn.fit.iuh.thesis_service.services.committee.CommitteeMemberService;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeBasicInfo;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeWithMembersResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeMemberResponse;
import vn.iuh.grpc.*;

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
    private final CommitteeMemberService committeeMemberService;

    @Override
    public void getCommitteeMembers(CommitteeMembersRequest request, StreamObserver<CommitteeMembersResponse> responseObserver) {
        try {
            log.info("Getting committee members for committee: {}", request.getCommitteeId());
            
            List<String> memberIds = committeeMemberService.findByCommitteeId(request.getCommitteeId())
                    .stream()
                    .map(CommitteeMemberResponse::getUserId)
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
    
    @Override
    public void getCommitteesByMember(CommitteesByMemberRequest request, StreamObserver<CommitteesByMemberResponse> responseObserver) {
        try {
            log.info("Getting committees for user: {}", request.getMemberId());
            
            List<CommitteeBasicInfo> committees = committeeService.getCommitteesByMemberId(request.getMemberId());

            List<vn.iuh.grpc.CommitteeBasicInfo> grpcCommittees = committees.stream()
                    .map(committee -> vn.iuh.grpc.CommitteeBasicInfo.newBuilder()
                            .setId(committee.getId())
                            .setName(committee.getName())
                            .setPeriodId(committee.getPeriodId())
                            .build())
                    .toList();

            CommitteesByMemberResponse response = CommitteesByMemberResponse.newBuilder()
                    .addAllCommittees(grpcCommittees)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
            log.info("Successfully returned {} committees for user: {}", committees.size(), request.getMemberId());
        } catch (Exception e) {
            log.error("Error getting committees for user {}: {}", request.getMemberId(), e.getMessage());
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void getCommitteeInfo(CommitteeInfoRequest request, StreamObserver<CommitteeInfoResponse> responseObserver) {
        try {
            log.info("Getting committee info for committee: {}", request.getCommitteeId());
            
            CommitteeResponse committee = committeeService.findById(request.getCommitteeId());

            CommitteeInfoResponse response = CommitteeInfoResponse.newBuilder()
                    .setId(committee.getId())
                    .setName(committee.getName())
                    .setPeriodId(committee.getPeriodId())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
            log.info("Successfully returned committee info for committee: {}", request.getCommitteeId());
        } catch (Exception e) {
            log.error("Error getting committee info for committee {}: {}", request.getCommitteeId(), e.getMessage());
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void getAllCommitteesWithMembersByPeriod(AllCommitteesWithMembersByPeriodRequest request, StreamObserver<AllCommitteesWithMembersByPeriodResponse> responseObserver) {
        try {
            log.info("Getting all committees with members for period: {}", request.getPeriodId());
            
            List<CommitteeWithMembersResponse> committees = committeeService.getAllCommitteesWithMembersByPeriod(request.getPeriodId());

            List<vn.iuh.grpc.CommitteeWithMembers> grpcCommittees = committees.stream()
                    .map(committee -> vn.iuh.grpc.CommitteeWithMembers.newBuilder()
                            .setId(committee.getId())
                            .setName(committee.getName())
                            .addAllMemberIds(committee.getMemberIds())
                            .build())
                    .toList();

            AllCommitteesWithMembersByPeriodResponse response = AllCommitteesWithMembersByPeriodResponse.newBuilder()
                    .addAllCommittees(grpcCommittees)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
            log.info("Successfully returned {} committees with members for period: {}", committees.size(), request.getPeriodId());
        } catch (Exception e) {
            log.error("Error getting all committees with members for period {}: {}", request.getPeriodId(), e.getMessage());
            responseObserver.onError(e);
        }
    }
}
