package vn.iuh.fit.document_service.services.grpc.client;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import vn.iuh.grpc.CohortFindByIdRequest;
import vn.iuh.grpc.CohortFindByIdResponse;
import vn.iuh.grpc.CohortServiceGrpc;
import vn.iuh.grpc.ProgramVersionByIdRequest;
import vn.iuh.grpc.ProgramVersionByIdResponse;
import vn.iuh.grpc.ProgramVersionServiceGrpc;

@Service
@RequiredArgsConstructor
@Slf4j
public class ThesisServiceGrpcClient {

    @GrpcClient("thesis-service")
    private CohortServiceGrpc.CohortServiceBlockingStub cohortServiceBlockingStub;

    @GrpcClient("thesis-service")
    private ProgramVersionServiceGrpc.ProgramVersionServiceBlockingStub programVersionServiceBlockingStub;

    public CohortFindByIdResponse findCohortById(String cohortId) {
        try {
            log.info("Gửi yêu cầu gRPC đến Thesis Service để lấy cohort theo ID: {}", cohortId);
            CohortFindByIdRequest request = CohortFindByIdRequest.newBuilder()
                    .setId(cohortId)
                    .build();
            CohortFindByIdResponse response = cohortServiceBlockingStub.findById(request);
            log.info("Nhận phản hồi gRPC từ Thesis Service cho cohort ID: {}", cohortId);
            return response;
        } catch (Exception e) {
            log.error("Lỗi khi lấy cohort từ Thesis Service, cohortId={}, error={}", cohortId, e.getMessage());
            return null;
        }
    }

    public ProgramVersionByIdResponse findProgramVersionById(String programVersionId) {
        try {
            log.info("Gửi yêu cầu gRPC đến Thesis Service để lấy program version theo ID: {}", programVersionId);
            ProgramVersionByIdRequest request = ProgramVersionByIdRequest.newBuilder()
                    .setId(programVersionId)
                    .build();
            ProgramVersionByIdResponse response = programVersionServiceBlockingStub.findProgramVersionById(request);
            log.info("Nhận phản hồi gRPC từ Thesis Service cho program version ID: {}", programVersionId);
            return response;
        } catch (Exception e) {
            log.error("Lỗi khi lấy program version từ Thesis Service, programVersionId={}, error={}", programVersionId, e.getMessage());
            return null;
        }
    }
}
















