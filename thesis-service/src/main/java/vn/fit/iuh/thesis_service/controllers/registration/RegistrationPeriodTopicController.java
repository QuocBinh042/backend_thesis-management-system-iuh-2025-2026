package vn.fit.iuh.thesis_service.controllers.registration;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import vn.fit.iuh.thesis_service.constants.AppConstants;
import vn.fit.iuh.thesis_service.dtos.request.registration.RegistrationPeriodTopicCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicsGetUserByFacultyResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.RegistrationPeriodTopicsResponse;
import vn.fit.iuh.thesis_service.services.registration.RegistrationPeriodTopicService;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RegistrationPeriodTopicController.java
 * @date 7/6/2025 12:36 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@RestController
@RequestMapping("/registration-period-topics")
@RequiredArgsConstructor
@Slf4j
public class RegistrationPeriodTopicController {
    private final RegistrationPeriodTopicService registrationPeriodTopicService;
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

    @PostMapping()
    public ResponseEntity<RegistrationPeriodTopicCreateResponse> createRegistrationPeriodTopic(
            @AuthenticationPrincipal Jwt principal,
            @Valid
            @RequestBody RegistrationPeriodTopicCreateRequest registrationPeriodTopicCreateRequest) {
        String sub = principal.getSubject();
        String facultyId = null;
        if (sub != null && !sub.isBlank()) {
            log.info("Fetching user by ID: {}", sub);
            FetcherUserByIdRequest getUserByIdRequest = FetcherUserByIdRequest.newBuilder()
                    .setId(sub)
                    .build();
            FetcherUserByIdResponse userResponse = studentServiceBlockingStub.fetcherUserById(getUserByIdRequest);
            facultyId = userResponse.getFacultyId();
        }
        log.info("Faculty ID: {}", facultyId);
        RegistrationPeriodTopicCreateResponse response = registrationPeriodTopicService.createRegistrationPeriodTopic(registrationPeriodTopicCreateRequest, facultyId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("")
    public ResponseEntity<PaginationResponse<RegistrationPeriodTopicsResponse>> getAllRegistrationPeriodTopics(
            @AuthenticationPrincipal Jwt principal,
            @RequestParam(defaultValue = AppConstants.PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.PAGE_SIZE) int pageSize,
            @RequestParam(defaultValue = "startTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        String sub = principal.getSubject();
        String facultyId = null;
        if (sub != null && !sub.isBlank()) {
            FetcherUserByIdRequest getUserByIdRequest = FetcherUserByIdRequest.newBuilder()
                    .setId(sub)
                    .build();
            FetcherUserByIdResponse userResponse = studentServiceBlockingStub.fetcherUserById(getUserByIdRequest);
            facultyId = userResponse.getFacultyId();
        }
        return ResponseEntity.ok(registrationPeriodTopicService.getAllRegistrationPeriodTopics(page, pageSize, sortBy, sortDir, facultyId));
    }

//    //    Get user by faculty ID
//    @GetMapping("/get-by-faculty")
//    public ResponseEntity<RegistrationPeriodTopicsGetUserByFacultyResponse> getRegistrationPeriodTopicsByFacultyId(
//            @AuthenticationPrincipal Jwt principal
//    ) {
//        String sub = principal.getSubject();
//        String facultyId = null;
//        if (sub != null && !sub.isBlank()) {
//            FetcherUserByIdRequest getUserByIdRequest = FetcherUserByIdRequest.newBuilder()
//                    .setId(sub)
//                    .build();
//            FetcherUserByIdResponse userResponse = studentServiceBlockingStub.fetcherUserById(getUserByIdRequest);
//            facultyId = userResponse.getFacultyId();
//        }
//        log.info("Fetching registration period topics for faculty ID: {}", facultyId);
//        RegistrationPeriodTopicsGetUserByFacultyResponse response = registrationPeriodTopicService.getRegistrationPeriodTopicsByFacultyId(facultyId, sub);
//        if (response == null) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
//        }
//        return ResponseEntity.ok(response);
//    }
}
