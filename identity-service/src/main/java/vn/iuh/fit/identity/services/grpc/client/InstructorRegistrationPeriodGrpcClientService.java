package vn.iuh.fit.identity.services.grpc.client;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.grpc.InstructorRegistrationPeriodServiceGrpc;
import vn.iuh.grpc.PeriodIdRequest;
import vn.iuh.grpc.PeriodInstructorIdsResponse;

@Service
@RequiredArgsConstructor
public class InstructorRegistrationPeriodGrpcClientService {

    @GrpcClient("thesis-service")
    private InstructorRegistrationPeriodServiceGrpc.InstructorRegistrationPeriodServiceStub instructorRegistrationPeriodServiceStub;

    public Mono<PeriodInstructorIdsResponse> getInstructorIdsByPeriodId(String periodId) {
        return Mono.create(sink -> {
            PeriodIdRequest request = PeriodIdRequest.newBuilder()
                    .setPeriodId(periodId)
                    .build();

            instructorRegistrationPeriodServiceStub.getInstructorIdsByPeriodId(request, new StreamObserver<>() {
                @Override
                public void onNext(PeriodInstructorIdsResponse response) {
                    sink.success(response);
                }

                @Override
                public void onError(Throwable t) {
                    sink.error(t);
                }

                @Override
                public void onCompleted() {
                }
            });
        });
    }
}


