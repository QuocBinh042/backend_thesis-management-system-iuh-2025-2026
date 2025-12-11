package vn.fit.iuh.thesis_service.services.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.fit.iuh.thesis_service.dtos.request.academic.ClassGroupFindByCodeRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.ClassGroupFindByCodeResponse;
import vn.fit.iuh.thesis_service.services.academic.ClassGroupService;
import vn.iuh.grpc.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupGrpcServer.java
 * @date 6/17/2025 1:55 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@GrpcService
@RequiredArgsConstructor
public class ClassGroupGrpcServer extends ClassGroupServiceGrpc.ClassGroupServiceImplBase {
    private final ClassGroupService classGroupService;

    @Override
    public void findByCode(ClassGroupRequest request, StreamObserver<ClassGroupResponse> responseObserver) {
        try {
            ClassGroupFindByCodeRequest reqDto = ClassGroupFindByCodeRequest.builder()
                    .code(request.getCode())
                    .build();

            ClassGroupFindByCodeResponse resDto = classGroupService.findByCode(reqDto);

            if (resDto == null) {
                responseObserver.onError(
                        io.grpc.Status.NOT_FOUND
                                .withDescription("Class group not found with code: " + request.getCode())
                                .asRuntimeException()
                );
                return;
            }

            ClassGroupResponse response = ClassGroupResponse.newBuilder()
                    .setId(resDto.getId())
                    .setCode(resDto.getCode())
                    .setName(resDto.getName())
                    .setCohort(resDto.getCohortId())
                    .setMajor(resDto.getMajorId())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription("Internal error while processing request")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void findById(ClassGroupFIndByIdRequest request, StreamObserver<ClassGroupFindByIdResponse> responseObserver) {

        try {
            String classGroupId = request.getId();

            vn.fit.iuh.thesis_service.dtos.response.academic.ClassGroupResponse resDto = classGroupService.findById(classGroupId);

            if (resDto == null) {
                responseObserver.onError(
                        io.grpc.Status.NOT_FOUND
                                .withDescription("Class group not found with id: " + request.getId())
                                .asRuntimeException()
                );
                return;
            }

            ClassGroupFindByIdResponse.Builder responseBuilder = ClassGroupFindByIdResponse.newBuilder()
                    .setId(resDto.getId())
                    .setCode(resDto.getCode())
                    .setName(resDto.getName())
                    .setCohortId(resDto.getCohortId())
                    .setMajorId(resDto.getMajorId());
            
            if (resDto.getMasterTrack() != null) {
                responseBuilder.setMasterTrack(resDto.getMasterTrack().name());
            }
            
            ClassGroupFindByIdResponse response = responseBuilder.build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription("Internal error while processing request")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }
}
