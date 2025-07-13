 package vn.fit.iuh.thesis_service.services.impl;

import com.mongodb.lang.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.domain.Faculty;
import vn.fit.iuh.thesis_service.domain.SupervisorRegistrationPeriod;
import vn.fit.iuh.thesis_service.domain.Program;
import vn.fit.iuh.thesis_service.domain.RegistrationPeriodTopic;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.SupervisorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.*;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.InstructorFacultyMismatchException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.RegistrationPeriodClosedException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.SupervisorRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.SupervisorRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;
import vn.fit.iuh.thesis_service.services.SupervisorRegistrationPeriodService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;
import vn.iuh.grpc.*;
import vn.fit.iuh.thesis_service.dtos.response.SupervisorSummaryResponse;
import vn.fit.iuh.thesis_service.repositories.SupervisorAssignmentRepository;
import vn.fit.iuh.thesis_service.domain.SupervisorAssignment;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.domain.Cohort;
import vn.fit.iuh.thesis_service.repositories.CohortRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramVersionRepository;
import vn.fit.iuh.thesis_service.domain.ProgramVersion;
import org.springframework.beans.factory.annotation.Autowired;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRegistrationPeriodServiceImpl.java
 * @date 6/27/2025 5:16 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Service
@RequiredArgsConstructor
@Log4j2
public class SupervisorRegistrationPeriodServiceImpl implements SupervisorRegistrationPeriodService {
    private final SupervisorRegistrationPeriodRepository supervisorRegistrationPeriodRepository;
    private final ProgramRepository programRepository;
    private final FacultyRepository facultyRepository;
    private final SupervisorRegistrationPeriodMapper supervisorRegistrationPeriodMapper;
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;
    private final SupervisorAssignmentRepository supervisorAssignmentRepository;
    private final CohortRepository cohortRepository;
    private final ProgramVersionRepository programVersionRepository;
    private final UserContextUtil userContextUtil;
    private final PaginationService paginationService;

    @Override
    public SupervisorRegistrationPeriodCreateResponse createInstructorRegistrationPeriodForMaster(SupervisorRegistrationPeriodCreateRequest request, @Nullable String facultyIdFromUser) {
        log.info("Creating instructor registration period for master with request: {}", request);
        String facultyId = Optional.ofNullable(facultyIdFromUser)
                .filter(id -> !id.isBlank())
                .orElseGet(() -> Optional.ofNullable(request.getFacultyId())
                        .filter(id -> !id.isBlank())
                        .orElseThrow(() -> new NotFoundException("Không xác định được khoa (facultyId).")));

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

        Instant startDate = request.getRegistrationPeriod().getStartDate();
        Instant endDate = request.getRegistrationPeriod().getEndDate();

        List<SupervisorRegistrationPeriod> existingPeriods = supervisorRegistrationPeriodRepository.findByTimeOverlap(startDate, endDate, facultyId);

        log.info("existingPeriods: {}", existingPeriods);
        if (!existingPeriods.isEmpty()) {
            throw new ConflictException("Đã có đợt đăng ký trong khoảng thời gian này.");
        }

        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodMapper.toEntity(request);
        entity.setEnabled(true);
        entity.setStartDate(request.getRegistrationPeriod().getStartDate());
        entity.setEndDate(request.getRegistrationPeriod().getEndDate());
        entity.setFacultyId(facultyId);
        SupervisorRegistrationPeriod saved = supervisorRegistrationPeriodRepository.save(entity);
        return supervisorRegistrationPeriodMapper.toResponseCreate(saved);
    }

    @Override
    public PaginationResponse<SupervisorRegistrationPeriodResponse> findAll(int page, int pageSize, String sortBy, String sortDir, @Nullable String facultyId) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(direction, sortBy));

        Page<SupervisorRegistrationPeriod> result;

        if (facultyId != null && !facultyId.isBlank()) {
            result = supervisorRegistrationPeriodRepository.findAllByFacultyId(facultyId, pageable);
        } else {
            result = supervisorRegistrationPeriodRepository.findAll(pageable);
        }

        Set<String> facultyIds = result.getContent()
                .stream()
                .map(SupervisorRegistrationPeriod::getFacultyId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, Faculty> facultyMap = facultyRepository.findAllById(facultyIds)
                .stream()
                .collect(Collectors.toMap(Faculty::getId, Function.identity()));

        List<SupervisorRegistrationPeriodResponse> data = result.getContent()
                .stream()
                .map(supervisorRegistrationPeriodMapper::toResponse)
                .peek(res -> {
                    Faculty faculty = facultyMap.get(res.getFacultyId());
                    if (faculty != null) {
                        res.setFacultyName(faculty.getName());
                        res.setFacultyCode(faculty.getCode());
                    }
                })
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
    public SupervisorRegistrationPeriodFindByIdResponse findById(String id, int page, int size) {
        log.info("Finding instructor registration period by ID: {}", id);
        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodRepository.findById(id)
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

        List<SupervisorRegistrationPeriodFindByIdResponse.InstructorInfo> instructorInfos =
                pagedInstructorIds.stream()
                        .map(instrId -> {
                            GetUserByIdResponse userResponse = studentServiceBlockingStub.getUserById(
                                    GetUserByIdRequest.newBuilder().setUserId(instrId).build()
                            );
                            List<AcademicDegree> degrees = userResponse.getDegreesList().stream()
                                    .map(AcademicDegree::valueOf)
                                    .toList();
                            return new SupervisorRegistrationPeriodFindByIdResponse.InstructorInfo(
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

        PaginationResponse<SupervisorRegistrationPeriodFindByIdResponse.InstructorInfo> pagination =
                PaginationResponse.<SupervisorRegistrationPeriodFindByIdResponse.InstructorInfo>builder()
                        .items(instructorInfos)
                        .currentPage(page)
                        .pageSize(size)
                        .totalElements(instructorIds.size())
                        .totalPages((int) Math.ceil((double) instructorIds.size() / size))
                        .build();


        SupervisorRegistrationPeriodFindByIdResponse response =
                supervisorRegistrationPeriodMapper.toResponseFindById(entity);
        String facultyId = entity.getFacultyId();
        if (facultyId != null && !facultyId.isBlank()) {
            Faculty faculty = facultyRepository.findById(facultyId)
                    .orElseThrow(() -> new NotFoundException("Không tìm thấy khoa với ID: " + facultyId));
            response.setFacultyId(faculty.getId());
            response.setFacultyName(faculty.getName());
            response.setFacultyCode(faculty.getCode());
        }
        response.setProgramNames(programNames);
        response.setInstructors(pagination);

        return response;
    }

    @Override
    public SupervisorAssignmentPeriodResponse getLatestActivePeriodByFaculty(@Nullable String facultyId) {
        // Ưu tiên facultyId truyền vào, nếu null/blank thì lấy từ context
        String effectiveFacultyId = (facultyId == null || facultyId.isBlank())
                ? userContextUtil.getCurrentUserFacultyId()
                : facultyId;

        if (effectiveFacultyId == null || effectiveFacultyId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Không xác định được khoa của người dùng hiện tại.");
        }

        Instant now = Instant.now();

        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodRepository
                .findFirstByEnabledTrueAndEndDateAfterAndFacultyIdOrderByStartDateDescCreatedAtDesc(now, effectiveFacultyId)
                .orElseThrow(() -> new NotFoundException(
                        "Không tìm thấy kỳ đăng ký hướng dẫn viên đang hoạt động cho khoa đã chỉ định."
                ));

        log.info("entity: {}", entity);

        List<SupervisorAssignmentPeriodResponse.InstructorInfo> instructorInfos = entity.getInstructorIds().stream()
                .map(instrId -> {
                    GetUserByIdResponse userResponse = studentServiceBlockingStub.getUserById(
                            GetUserByIdRequest.newBuilder().setUserId(instrId).build()
                    );
                    List<AcademicDegree> degrees = userResponse.getDegreesList().stream()
                            .map(AcademicDegree::valueOf)
                            .toList();
                    return new SupervisorAssignmentPeriodResponse.InstructorInfo(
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

        SupervisorAssignmentPeriodResponse response = supervisorRegistrationPeriodMapper.toAssignmentPeriodResponse(entity);
        response.setInstructors(instructorInfos);

        return response;
    }

    @Override
    public SupervisorRegistrationPeriodUpdateResponse updatePeriod(SupervisorRegistrationPeriodUpdateRequest request) {

        log.info("Updating instructor registration period with ID: {}", request.getId());
        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));
        if (!entity.isEnabled()) {
            log.warn("Yêu cầu cập nhật bị từ chối vì đợt đăng ký đã bị đóng.");
            throw new RegistrationPeriodClosedException("Không thể cập nhật khi đợt đăng ký đã bị đóng.");
        }
        entity.setRegistrationName(request.getRegistrationName());
        entity.setEnabled(request.isEnabled());
        entity.setStartDate(request.getStartDate());
        entity.setEndDate(request.getEndDate());
        entity.setDescription(request.getDescription());

        List<String> programIds = request.getProgramIds();
        List<Program> programs = programRepository.findAllById(programIds);
        if (programs.size() != programIds.size()) {
            List<String> invalidIds = programIds.stream()
                    .filter(id -> programs.stream().noneMatch(p -> p.getId().equals(id)))
                    .toList();
            log.error("Invalid program IDs: {}", invalidIds);
            throw new NotFoundException("Không tìm thấy chương trình với ID: " + String.join(", ", invalidIds));
        }
        entity.setProgramIds(programs.stream().map(Program::getId).toList());

        SupervisorRegistrationPeriod saved = supervisorRegistrationPeriodRepository.save(entity);
        log.info("Successfully updated instructor registration period with ID: {}", request.getId());
        return supervisorRegistrationPeriodMapper.toResponseUpdate(saved);
    }

    @Override
    public SupervisorRegistrationPeriodCreateResponse appendInstructorsToPeriod(SupervisorAppendInstructorsToPeriodRequest request) {
        log.info("Appending instructors to period with ID: {}", request.getId());

        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));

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

        List<String> mismatchedFaculty = new ArrayList<>();
        for (String uid : userIds) {
            var user = studentServiceBlockingStub.fetcherUserById(
                    vn.iuh.grpc.FetcherUserByIdRequest.newBuilder().setId(uid).build()
            );

            if (!user.getFacultyId().equals(entity.getFacultyId())) {
                mismatchedFaculty.add(user.getFullName());
            }
        }

        if (!mismatchedFaculty.isEmpty()) {
            log.error("Instructors không thuộc khoa: {}", mismatchedFaculty);
            throw new InstructorFacultyMismatchException("Chỉ được thêm giảng viên thuộc khoa của bạn vào kỳ đợt đăng ký này"
                    + " - Giảng viên không thuộc khoa: " + String.join(", ", mismatchedFaculty));
        }

        entity.getInstructorIds().addAll(userIds);
        SupervisorRegistrationPeriod saved = supervisorRegistrationPeriodRepository.save(entity);
        log.info("Successfully appended instructors to period with ID: {}", request.getId());

        return supervisorRegistrationPeriodMapper.toResponseCreate(saved);
    }


    @Override
    public SupervisorAppendInstructorsToPeriodRequest removeInstructorsFromPeriod(SupervisorRemoveInstructorsToPeriodRequest request) {
        log.info("Removing instructors from period with ID: {}", request.getId());

        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));

        entity.getInstructorIds().remove(request.getInstructorId());

        SupervisorRegistrationPeriod saved = supervisorRegistrationPeriodRepository.save(entity);

        log.info("Successfully removed instructors from period with ID: {}", request.getId());

        SupervisorAppendInstructorsToPeriodRequest response = new SupervisorAppendInstructorsToPeriodRequest();
        response.setId(saved.getId());
        response.setInstructorIds(saved.getInstructorIds());
        return response;
    }

    @Override
    public PaginationResponse<SupervisorSummaryResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize) {
        SupervisorRegistrationPeriod period = supervisorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đợt đăng ký giảng viên với id: " + periodId));
        List<String> instructorIds = period.getInstructorIds();
        PaginationResponse<String> pagedIds = paginationService.paginate(instructorIds, page, pageSize);
        List<SupervisorSummaryResponse> items = pagedIds.getItems().stream().map(instrId -> {
            var userResponse = studentServiceBlockingStub.fetcherUserById(
                FetcherUserByIdRequest.newBuilder().setId(instrId).build()
            );
            List<String> degrees = userResponse.getDegreesList().stream().toList();

            String facultyName = facultyRepository.findById(userResponse.getFacultyId())
                    .map(Faculty::getName)
                    .orElse("Unknown Faculty");

            return SupervisorSummaryResponse.builder()
                    .id(userResponse.getId())
                    .personCode(userResponse.getUsername())
                    .fullName(userResponse.getFullName())
                    .email(userResponse.getEmail())
                    .organization(userResponse.getOrganization())
                    .position(userResponse.getPosition())
                    .degrees(degrees)
                    .isInternal(userResponse.getIsInternal())
                    .facultyName(facultyName)
                    .masterCount(userResponse.getMasterStudentCount())
                    .doctoralCount(userResponse.getDoctoralStudentCount())
                    .build();
        }).toList();
        return new PaginationResponse<>(
                items,
                pagedIds.getTotalElements(),
                pagedIds.getTotalPages(),
                pagedIds.getCurrentPage(),
                pagedIds.getPageSize()
        );
    }

}