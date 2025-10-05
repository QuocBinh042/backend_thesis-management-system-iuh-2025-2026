package vn.iuh.fit.file.services.grpc.client;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import reactor.core.publisher.Mono;
import vn.iuh.fit.file.utils.FutureUtils;
import vn.iuh.grpc.ProgramByIdRequest;
import vn.iuh.grpc.ProgramByIdResponse;
import vn.iuh.grpc.ProgramServiceGrpc;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProgramGrpcClient {
    @GrpcClient("thesis-service")
    private ProgramServiceGrpc.ProgramServiceFutureStub programStub;

    public Mono<ProgramByIdResponse> getProgramById(ProgramByIdRequest request) {
        log.info("Fetching program details for ID: {}", request.getId());
        return Mono.fromFuture(FutureUtils.toCompletableFuture(programStub.findProgramById(request)))
                .doOnNext(response -> log.info("Received program details: {}", response))
                .doOnError(error -> log.error("Error fetching program details: {}", error.getMessage()));
    }

}
