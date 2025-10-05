package vn.fit.iuh.thesis_service.services.grpc;

import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import vn.fit.iuh.thesis_service.domain.registration.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorRegistrationPeriodRepository;
import vn.iuh.grpc.InstructorRegistrationPeriodServiceGrpc;
import vn.iuh.grpc.PeriodIdRequest;
import vn.iuh.grpc.PeriodInstructorIdsResponse;
import io.grpc.stub.StreamObserver;

import java.util.List;

@GrpcService
@RequiredArgsConstructor
public class InstructorRegistrationPeriodGrpcServer extends InstructorRegistrationPeriodServiceGrpc.InstructorRegistrationPeriodServiceImplBase {

    private final InstructorRegistrationPeriodRepository instructorRegistrationPeriodRepository;

    @Override
    public void getInstructorIdsByPeriodId(PeriodIdRequest request, StreamObserver<PeriodInstructorIdsResponse> responseObserver) {
        String periodId = request.getPeriodId();

        try {
            InstructorRegistrationPeriod period = instructorRegistrationPeriodRepository.findById(periodId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy kỳ đăng ký giảng viên với ID: " + periodId));

            List<String> instructorIds = period.getInstructorIds();
            PeriodInstructorIdsResponse response = PeriodInstructorIdsResponse.newBuilder()
                    .addAllInstructorIds(instructorIds != null ? instructorIds : List.of())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (RuntimeException ex) {
            responseObserver.onError(io.grpc.Status.NOT_FOUND
                    .withDescription(ex.getMessage())
                    .asRuntimeException());
        }
    }
}


