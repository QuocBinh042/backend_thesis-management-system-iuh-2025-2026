package vn.iuh.fit.identity.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import vn.iuh.grpc.FacultyFindByIdRequest;
import vn.iuh.grpc.FacultyFindByIdResponse;
import vn.iuh.grpc.FacultyServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyContextUtil.java
 * @date 8/20/2025 9:01 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FacultyContextUtil {

    @GrpcClient("thesis-service")
    private FacultyServiceGrpc.FacultyServiceBlockingStub facultyServiceStub;

    public Mono<FacultyFindByIdResponse> findFacultyById(String facultyId) {
        if (facultyId == null || facultyId.isBlank()) {
            return Mono.empty();
        }

        FacultyFindByIdRequest request = FacultyFindByIdRequest.newBuilder()
                .setId(facultyId)
                .build();

        return Mono.fromCallable(() -> facultyServiceStub.findById(request))
                .subscribeOn(Schedulers.boundedElastic())
                .doOnError(e -> log.warn("Failed to fetch faculty with ID {}: {}", facultyId, e.getMessage()))
                .onErrorResume(e -> {
                    log.warn("Error calling faculty service for ID {}: {}", facultyId, e.getMessage());
                    return Mono.empty();
                });
    }

    public Mono<String> getFacultyName(String facultyId, String defaultValue) {
        return findFacultyById(facultyId)
                .map(FacultyFindByIdResponse::getName)
                .defaultIfEmpty(defaultValue != null ? defaultValue : "Khoa/Viện không xác định");
    }
}
