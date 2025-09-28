package vn.fit.iuh.thesis_service.services.grpc;

import java.time.Instant;
import java.util.List;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.dtos.request.academic.AcademicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.AcademicCreateResponse;
import vn.fit.iuh.thesis_service.services.academic.AcademicHistoryService;
import vn.iuh.grpc.AcademicHistoryCreateRequest;
import vn.iuh.grpc.AcademicHistoryCreateResponse;
import vn.iuh.grpc.AcademicHistoryServiceGrpc.AcademicHistoryServiceImplBase;

@GrpcService
@RequiredArgsConstructor
public class AcademicHistoryGrpcServer extends AcademicHistoryServiceImplBase {
    private final AcademicHistoryService academicHistoryService;

    @Override
    public void createAcademicHistory(AcademicHistoryCreateRequest request,
            StreamObserver<AcademicHistoryCreateResponse> responseObserver) {
        try {
            AcademicCreateRequest createRequest = AcademicCreateRequest.builder()
                    .userId(request.getUserId())
                    .organization(request.getOrganization())
                    .position(request.getPosition())
                    .effectiveDate(Instant.parse(request.getEffectiveDate()))
                    .degrees(request.getDegreesList().stream()
                            .map(AcademicDegree::valueOf)
                            .toList())
                    .build();
            List<AcademicCreateResponse> createdList = academicHistoryService.createAcademicHistory(createRequest);
            for (AcademicCreateResponse resDto : createdList) {
                AcademicHistoryCreateResponse response = AcademicHistoryCreateResponse.newBuilder()
                        .setId(resDto.getId())
                        .setUserId(resDto.getUserId())
                        .setOrganization(resDto.getOrganization())
                        .setPosition(resDto.getPosition())
                        .setEffectiveDate(resDto.getEffectiveDate().toString())
                        .addAllDegrees(resDto.getDegrees().stream()
                                .map(Enum::name)
                                .toList())
                        .build();
                responseObserver.onNext(response);
            }
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription("Internal error while processing request")
                            .withCause(e)
                            .asRuntimeException());
        }
    }

}
