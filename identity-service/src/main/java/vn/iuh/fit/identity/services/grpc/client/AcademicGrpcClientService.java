package vn.iuh.fit.identity.services.grpc.client;

import org.springframework.stereotype.Service;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import reactor.core.publisher.Mono;
import vn.iuh.grpc.AcademicHistoryCreateRequest;
import vn.iuh.grpc.AcademicHistoryCreateResponse;
import vn.iuh.grpc.AcademicHistoryServiceGrpc;

@Service
@RequiredArgsConstructor
@Slf4j
public class AcademicGrpcClientService {
    @GrpcClient("thesis-service")
    private AcademicHistoryServiceGrpc.AcademicHistoryServiceStub academicHistoryServiceStub;

    public Mono<AcademicHistoryCreateResponse> createAcademicHistory(AcademicHistoryCreateRequest request) {
        return Mono.create(
                sink -> academicHistoryServiceStub.createAcademicHistory(request, new StreamObserver<>() {
                    @Override
                    public void onNext(AcademicHistoryCreateResponse response) {
                        sink.success(response);
                    }

                    @Override
                    public void onError(Throwable t) {
                        sink.error(t);
                    }

                    @Override
                    public void onCompleted() {
                        // No action needed on completion
                    }
                }));
    }

}
