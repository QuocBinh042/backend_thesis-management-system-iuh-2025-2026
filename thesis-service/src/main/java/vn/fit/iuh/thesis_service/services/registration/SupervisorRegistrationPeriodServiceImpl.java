package vn.fit.iuh.thesis_service.services.registration;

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
import vn.fit.iuh.thesis_service.domain.academic.Faculty;
import vn.fit.iuh.thesis_service.domain.registration.SupervisorRegistrationPeriod;
import vn.fit.iuh.thesis_service.domain.academic.Program;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.SupervisorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.InstructorFacultyMismatchException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.RegistrationPeriodClosedException;
import vn.fit.iuh.thesis_service.mappers.registration.SupervisorRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.registration.SupervisorRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramRepository;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;
import vn.iuh.grpc.*;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorSummaryResponse;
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
    private final UserContextUtil userContextUtil;
    private final PaginationService paginationService;

    @Override
    public SupervisorRegistrationPeriodCreateResponse createInstructorRegistrationPeriodForMaster(SupervisorRegistrationPeriodCreateRequest request, @Nullable String facultyIdFromUser) {
        log.info("[CREATE-PERIOD] Creating supervisor registration period for master, facultyIdFromUser={}, requestProgramCount={}, requestInstructorCount={}",
                facultyIdFromUser, request.getProgramIds().size(), request.getInstructorIds().size());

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
            log.error("[CREATE-PERIOD] Invalid program IDs found, invalidIds={}", invalidIds);
            throw new NotFoundException("Không tìm thấy chương trình với ID: " + String.join(", ", invalidIds));
        }
        log.debug("[CREATE-PERIOD] All program IDs validated successfully, validProgramCount={}", existingProgramIds.size());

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
            log.error("[CREATE-PERIOD] Invalid instructor IDs found, invalidIds={}", invalidUserIds);
            throw new NotFoundException("Không tìm thấy giảng viên với ID: " + String.join(", ", invalidUserIds));
        }

        Instant startDate = request.getRegistrationPeriod().getStartDate();
        Instant endDate = request.getRegistrationPeriod().getEndDate();

        List<SupervisorRegistrationPeriod> existingPeriods = supervisorRegistrationPeriodRepository.findByTimeOverlap(startDate, endDate, facultyId);

        log.debug("[CREATE-PERIOD] Checking time overlap, existingPeriodCount={}, facultyId={}", existingPeriods.size(), facultyId);
        if (!existingPeriods.isEmpty()) {
            throw new ConflictException("Đã có đợt đăng ký trong khoảng thời gian này.");
        }

        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodMapper.toEntity(request);
        entity.setEnabled(true);
        entity.setStartDate(request.getRegistrationPeriod().getStartDate());
        entity.setEndDate(request.getRegistrationPeriod().getEndDate());
        entity.setFacultyId(facultyId);
        SupervisorRegistrationPeriod saved = supervisorRegistrationPeriodRepository.save(entity);
        log.info("[CREATE-PERIOD] Successfully created supervisor registration period, periodId={}, facultyId={}", saved.getId(), facultyId);
        return supervisorRegistrationPeriodMapper.toResponseCreate(saved);
    }

    @Override
    public PaginationResponse<SupervisorRegistrationPeriodResponse> findAll(int page, int pageSize, String sortBy, String sortDir, @Nullable String facultyId) {
        log.info("[FIND-ALL-PERIODS] Finding all supervisor registration periods, page={}, pageSize={}, sortBy={}, sortDir={}, facultyId={}",
                page, pageSize, sortBy, sortDir, facultyId);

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

        PaginationResponse<SupervisorRegistrationPeriodResponse> response = new PaginationResponse<>(
                data,
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber() + 1,
                result.getSize()
        );

        log.info("[FIND-ALL-PERIODS] Found {} periods, currentPage={}, totalPages={}",
                response.getTotalElements(), response.getCurrentPage(), response.getTotalPages());
        return response;
    }

    @Override
    public SupervisorRegistrationPeriodFindByIdResponse findById(String id, int page, int size) {
        log.info("[FIND-PERIOD-BY-ID] Finding supervisor registration period by ID, periodId={}, page={}, size={}", id, page, size);

        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đăng ký giảng viên với ID: " + id));

        List<String> programNames = entity.getProgramIds().stream()
                .map(pid -> programRepository.findById(pid)
                        .orElseThrow(() -> new NotFoundException("Không tìm thấy chương trình với ID: " + pid))
                        .getName())
                .toList();

        List<String> instructorIds = entity.getInstructorIds();
        PaginationResponse<String> paginatedInstructorIds = paginationService.paginate(instructorIds, page, size);

        List<SupervisorRegistrationPeriodFindByIdResponse.InstructorInfo> instructorInfos =
                paginatedInstructorIds.getItems().stream()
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
                new PaginationResponse<>(
                        instructorInfos,
                        paginatedInstructorIds.getTotalElements(),
                        paginatedInstructorIds.getTotalPages(),
                        paginatedInstructorIds.getCurrentPage(),
                        paginatedInstructorIds.getPageSize()
                );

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

        log.info("[FIND-PERIOD-BY-ID] Found period with instructors, periodId={}, totalInstructors={}, currentPage={}, totalPages={}",
                id, pagination.getTotalElements(), pagination.getCurrentPage(), pagination.getTotalPages());
        return response;
    }

    @Override
    public SupervisorAssignmentPeriodResponse getLatestActivePeriodByFaculty(@Nullable String facultyId) {
        String effectiveFacultyId = (facultyId == null || facultyId.isBlank())
                ? userContextUtil.getCurrentUserFacultyId()
                : facultyId;

        log.info("[GET-LATEST-ACTIVE-PERIOD] Getting latest active period by faculty, requestedFacultyId={}, effectiveFacultyId={}",
                facultyId, effectiveFacultyId);

        if (effectiveFacultyId == null || effectiveFacultyId.isBlank()) {
            log.error("[GET-LATEST-ACTIVE-PERIOD] Cannot determine faculty ID for current user");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Không xác định được khoa của người dùng hiện tại.");
        }

        Instant now = Instant.now();

        Optional<SupervisorRegistrationPeriod> entityOpt = supervisorRegistrationPeriodRepository
                .findFirstByEnabledTrueAndEndDateAfterAndFacultyIdOrderByStartDateDescCreatedAtDesc(now, effectiveFacultyId);

        if (entityOpt.isEmpty()) {
            log.info("[GET-LATEST-ACTIVE-PERIOD] No active registration period found, facultyId={}", effectiveFacultyId);
            return null;
        }

        SupervisorRegistrationPeriod entity = entityOpt.get();
        log.info("[GET-LATEST-ACTIVE-PERIOD] Found active registration period, periodId={}, facultyId={}, instructorCount={}",
                entity.getId(), effectiveFacultyId, entity.getInstructorIds().size());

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

        log.info("[GET-LATEST-ACTIVE-PERIOD] Returning active period with instructors, periodId={}, instructorCount={}",
                entity.getId(), instructorInfos.size());
        return response;
    }

    @Override
    public SupervisorRegistrationPeriodUpdateResponse updatePeriod(SupervisorRegistrationPeriodUpdateRequest request) {
        log.info("[UPDATE-PERIOD] Updating supervisor registration period, periodId={}, enabled={}", request.getId(), request.isEnabled());

        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));
        if (!entity.isEnabled()) {
            log.warn("[UPDATE-PERIOD] Update request rejected - period already closed, periodId={}", request.getId());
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
            log.error("[UPDATE-PERIOD] Invalid program IDs found, periodId={}, invalidIds={}", request.getId(), invalidIds);
            throw new NotFoundException("Không tìm thấy chương trình với ID: " + String.join(", ", invalidIds));
        }
        entity.setProgramIds(programs.stream().map(Program::getId).toList());

        SupervisorRegistrationPeriod saved = supervisorRegistrationPeriodRepository.save(entity);
        log.info("[UPDATE-PERIOD] Successfully updated supervisor registration period, periodId={}", request.getId());
        return supervisorRegistrationPeriodMapper.toResponseUpdate(saved);
    }

    @Override
    public SupervisorRegistrationPeriodCreateResponse appendInstructorsToPeriod(SupervisorAppendInstructorsToPeriodRequest request) {
        log.info("[APPEND-INSTRUCTORS] Appending instructors to period, periodId={}, instructorCount={}",
                request.getId(), request.getInstructorIds().size());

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
            log.error("[APPEND-INSTRUCTORS] Invalid instructor IDs found, periodId={}, invalidIds={}", request.getId(), invalidUserIds);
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
            log.error("[APPEND-INSTRUCTORS] Faculty mismatch found, periodId={}, periodFacultyId={}, mismatchedInstructors={}",
                    request.getId(), entity.getFacultyId(), mismatchedFaculty);
            throw new InstructorFacultyMismatchException("Chỉ được thêm giảng viên thuộc khoa của bạn vào kỳ đợt đăng ký này"
                    + " - Giảng viên không thuộc khoa: " + String.join(", ", mismatchedFaculty));
        }

        entity.getInstructorIds().addAll(userIds);
        SupervisorRegistrationPeriod saved = supervisorRegistrationPeriodRepository.save(entity);
        log.info("[APPEND-INSTRUCTORS] Successfully appended instructors to period, periodId={}, totalInstructors={}",
                request.getId(), saved.getInstructorIds().size());

        return supervisorRegistrationPeriodMapper.toResponseCreate(saved);
    }

    @Override
    public SupervisorAppendInstructorsToPeriodRequest removeInstructorsFromPeriod(SupervisorRemoveInstructorsToPeriodRequest request) {
        log.info("[REMOVE-INSTRUCTOR] Removing instructor from period, periodId={}, instructorId={}",
                request.getId(), request.getInstructorId());

        SupervisorRegistrationPeriod entity = supervisorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));

        boolean removed = entity.getInstructorIds().remove(request.getInstructorId());
        if (!removed) {
            log.warn("[REMOVE-INSTRUCTOR] Instructor not found in period, periodId={}, instructorId={}",
                    request.getId(), request.getInstructorId());
        }

        SupervisorRegistrationPeriod saved = supervisorRegistrationPeriodRepository.save(entity);

        log.info("[REMOVE-INSTRUCTOR] Successfully removed instructor from period, periodId={}, instructorId={}, totalInstructors={}",
                request.getId(), request.getInstructorId(), saved.getInstructorIds().size());

        SupervisorAppendInstructorsToPeriodRequest response = new SupervisorAppendInstructorsToPeriodRequest();
        response.setId(saved.getId());
        response.setInstructorIds(saved.getInstructorIds());
        return response;
    }

    @Override
    public PaginationResponse<SupervisorSummaryResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize) {
        log.info("[GET-SUPERVISORS-WITH-COUNTS] Getting supervisors with student counts for period, periodId={}, page={}, pageSize={}",
                periodId, page, pageSize);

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

        log.info("[GET-SUPERVISORS-WITH-COUNTS] Retrieved supervisors with counts, periodId={}, totalSupervisors={}, returnedCount={}, currentPage={}, totalPages={}",
                periodId, pagedIds.getTotalElements(), items.size(), pagedIds.getCurrentPage(), pagedIds.getTotalPages());

        return new PaginationResponse<>(
                items,
                pagedIds.getTotalElements(),
                pagedIds.getTotalPages(),
                pagedIds.getCurrentPage(),
                pagedIds.getPageSize()
        );
    }
}