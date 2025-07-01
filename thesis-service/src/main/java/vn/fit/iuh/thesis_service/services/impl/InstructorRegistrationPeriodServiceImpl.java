package vn.fit.iuh.thesis_service.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
    import org.springframework.web.server.ResponseStatusException;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.domain.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.domain.Program;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.*;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.mappers.InstructorRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.InstructorRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;
import vn.fit.iuh.thesis_service.services.InstructorRegistrationPeriodService;
import vn.iuh.grpc.CheckUsersExistRequest;
import vn.iuh.grpc.GetUserByIdRequest;
import vn.iuh.grpc.GetUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorRegistrationPeriodServiceImpl.java
 * @date 6/27/2025 5:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
@Log4j2
public class InstructorRegistrationPeriodServiceImpl implements InstructorRegistrationPeriodService {
    private final InstructorRegistrationPeriodRepository instructorRegistrationPeriodRepository;
    private final ProgramRepository programRepository;
    private final InstructorRegistrationPeriodMapper instructorRegistrationPeriodMapper;
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;

    @Override
    public InstructorRegistrationPeriodCreateResponse createInstructorRegistrationPeriodForMaster(InstructorRegistrationPeriodCreateRequest request) {
        log.info("Creating instructor registration period for master with request: {}", request);

        List<String> programIds = request.getProgramIds();
        List<String> existingProgramIds = programRepository.findAllById(programIds)
                .stream()
                .map(Program::getId)
                .toList();

        List<String> invalidIds = programIds.stream()
                .filter(id -> !existingProgramIds.contains(id))
                .toList();

        if (!invalidIds.isEmpty()) {
            log.error("Invalid program IDs: {}", invalidIds);
            throw new NotFoundException("Không tìm thấy chương trình với ID: " + String.join(", ", invalidIds));
        }
        log.info("All program IDs are valid: {}", existingProgramIds);
        List<String> userIds = request.getInstructorIds();
        CheckUsersExistRequest checkUsersExistRequest = CheckUsersExistRequest.newBuilder()
                .addAllUserIds(userIds)
                .build();
        List<String> existingUserIds = studentServiceBlockingStub.checkUsersExist(checkUsersExistRequest)
                .getExistingUserIdsList()
                .stream()
                .toList();
        List<String> invalidUserIds = userIds.stream()
                .filter(id -> !existingUserIds.contains(id))
                .toList();
        if (!invalidUserIds.isEmpty()) {
            log.error("Invalid instructor IDs: {}", invalidUserIds);
            throw new NotFoundException("Không tìm thấy giảng viên với ID: " + String.join(", ", invalidUserIds));
        }

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodMapper.toEntity(request);
        entity.setEnabled(true);
        entity.setStartDate(request.getRegistrationPeriod().getStartDate());
        entity.setEndDate(request.getRegistrationPeriod().getEndDate());
        InstructorRegistrationPeriod saved = instructorRegistrationPeriodRepository.save(entity);
        return instructorRegistrationPeriodMapper.toResponseCreate(saved);
    }

    @Override
    public PaginationResponse<InstructorRegistrationPeriodResponse> findAll(int page, int pageSize, String sortBy, String sortDir) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(direction, sortBy));


        Page<InstructorRegistrationPeriod> result = instructorRegistrationPeriodRepository.findAll(pageable);

        List<InstructorRegistrationPeriodResponse> data = result.getContent()
                .stream()
                .map(instructorRegistrationPeriodMapper::toResponse)
                .toList();

        return new PaginationResponse<>(
                data,
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    @Override
    public InstructorRegistrationPeriodFindByIdResponse findById(String id, int page, int size) {
        log.info("Finding instructor registration period by ID: {}", id);
        InstructorRegistrationPeriod entity = instructorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đăng ký giảng viên với ID: " + id));

        List<String> programNames = entity.getProgramIds().stream()
                .map(pid -> programRepository.findById(pid)
                        .orElseThrow(() -> new NotFoundException("Không tìm thấy chương trình với ID: " + pid))
                        .getName())
                .toList();

        List<String> instructorIds = entity.getInstructorIds();

        int zeroBasedPage = Math.max(0, page - 1);
        int fromIndex = Math.min(zeroBasedPage * size, instructorIds.size());
        int toIndex = Math.min(fromIndex + size, instructorIds.size());
        List<String> pagedInstructorIds = instructorIds.subList(fromIndex, toIndex);

        List<InstructorRegistrationPeriodFindByIdResponse.InstructorInfo> instructorInfos =
                pagedInstructorIds.stream()
                        .map(instrId -> {
                            GetUserByIdResponse userResponse = studentServiceBlockingStub.getUserById(
                                    GetUserByIdRequest.newBuilder().setUserId(instrId).build()
                            );
                            List<AcademicDegree> degrees = userResponse.getDegreesList().stream()
                                    .map(AcademicDegree::valueOf)
                                    .toList();
                            return new InstructorRegistrationPeriodFindByIdResponse.InstructorInfo(
                                    userResponse.getId(),
                                    userResponse.getFullName(),
                                    userResponse.getOrganization(),
                                    userResponse.getPosition(),
                                    degrees,
                                    userResponse.getIsInternal(),
                                    userResponse.getFacultyName(),
                                    userResponse.getFacultyCode()
                            );
                        })
                        .toList();

        PaginationResponse<InstructorRegistrationPeriodFindByIdResponse.InstructorInfo> pagination =
                PaginationResponse.<InstructorRegistrationPeriodFindByIdResponse.InstructorInfo>builder()
                        .items(instructorInfos)
                        .currentPage(page)
                        .pageSize(size)
                        .totalElements(instructorIds.size())
                        .totalPages((int) Math.ceil((double) instructorIds.size() / size))
                        .build();

        InstructorRegistrationPeriodFindByIdResponse response =
                instructorRegistrationPeriodMapper.toResponseFindById(entity);
        response.setProgramNames(programNames);
        response.setInstructors(pagination);

        return response;
    }

//    @Override
//    public InstructorRegistrationPeriodResponse getLatestActivePeriodByFaculty(@Nullable String facultyId) {
//        if (facultyId == null || facultyId.isBlank()) {
//            facultyId = getCurrentUserFacultyId();
//            if (facultyId == null || facultyId.isBlank()) {
//                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
//                        "Không xác định được khoa của người dùng hiện tại.");            }
//        }
//        Instant now = Instant.now();
//        return instructorRegistrationPeriodRepository
//                .findFirstByEnabledTrueAndEndDateAfterAndFacultyIdOrderByStartDateDescCreatedAtDesc(now, facultyId)
//                .map(instructorRegistrationPeriodMapper::toResponse)
//                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đăng ký hướng dẫn viên đang hoạt động cho khoa đã chỉ định."));
//    }

    @Override
    public InstructorAssignmentPeriodResponse getLatestActivePeriodByFaculty(@Nullable String facultyId) {
        if (facultyId == null || facultyId.isBlank()) {
            facultyId = getCurrentUserFacultyId();
            if (facultyId == null || facultyId.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Không xác định được khoa của người dùng hiện tại.");            }
        }
        Instant now = Instant.now();

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodRepository
                .findFirstByEnabledTrueAndEndDateAfterAndFacultyIdOrderByStartDateDescCreatedAtDesc(now, facultyId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đăng ký hướng dẫn viên đang hoạt động cho khoa đã chỉ định."));

        log.info("entity: {}", entity);

        List<InstructorAssignmentPeriodResponse.InstructorInfo> instructorInfos = entity.getInstructorIds().stream()
                .map(instrId -> {
                    GetUserByIdResponse userResponse = studentServiceBlockingStub.getUserById(
                            GetUserByIdRequest.newBuilder().setUserId(instrId).build()
                    );
                    List<AcademicDegree> degrees = userResponse.getDegreesList().stream()
                            .map(AcademicDegree::valueOf)
                            .toList();
                    return new InstructorAssignmentPeriodResponse.InstructorInfo(
                            userResponse.getId(),
                            userResponse.getFullName(),
                            userResponse.getEmail(),
                            userResponse.getOrganization(),
                            userResponse.getPosition(),
                            degrees,
                            userResponse.getIsInternal(),
                            userResponse.getFacultyName()
                    );
                })
                .toList();

        InstructorAssignmentPeriodResponse response = instructorRegistrationPeriodMapper.toAssignmentPeriodResponse(entity);
        response.setInstructors(instructorInfos);

        return response;
    }


    private String getCurrentUserFacultyId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Object facultyIdClaim = jwtAuth.getToken().getClaim("facultyId");
            if (facultyIdClaim != null) {
                return facultyIdClaim.toString();
            }
        }
        return null;
    }
}
