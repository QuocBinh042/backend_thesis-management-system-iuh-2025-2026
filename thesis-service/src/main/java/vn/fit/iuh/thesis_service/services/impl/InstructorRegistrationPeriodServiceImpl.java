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
import vn.fit.iuh.thesis_service.domain.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.domain.Program;
import vn.fit.iuh.thesis_service.domain.RegistrationPeriodTopic;
import vn.fit.iuh.thesis_service.dtos.request.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.*;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.InstructorFacultyMismatchException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.RegistrationPeriodClosedException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.InstructorRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.InstructorRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.ProgramRepository;
import vn.fit.iuh.thesis_service.services.InstructorRegistrationPeriodService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;
import vn.iuh.grpc.*;
import vn.fit.iuh.thesis_service.dtos.response.InstructorSupervisorSummaryResponse;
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
    private final FacultyRepository facultyRepository;
    private final InstructorRegistrationPeriodMapper instructorRegistrationPeriodMapper;
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;
    private final SupervisorAssignmentRepository supervisorAssignmentRepository;
    private final CohortRepository cohortRepository;
    private final ProgramVersionRepository programVersionRepository;
    private final UserContextUtil userContextUtil;
    private final PaginationService paginationService;

    @Override
    public InstructorRegistrationPeriodCreateResponse createInstructorRegistrationPeriodForMaster(InstructorRegistrationPeriodCreateRequest request, @Nullable String facultyIdFromUser) {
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

        List<InstructorRegistrationPeriod> existingPeriods = instructorRegistrationPeriodRepository.findByTimeOverlap(startDate, endDate, facultyId);

        log.info("existingPeriods: {}", existingPeriods);
        if (!existingPeriods.isEmpty()) {
            throw new ConflictException("Đã có đợt đăng ký trong khoảng thời gian này.");
        }

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodMapper.toEntity(request);
        entity.setEnabled(true);
        entity.setStartDate(request.getRegistrationPeriod().getStartDate());
        entity.setEndDate(request.getRegistrationPeriod().getEndDate());
        entity.setFacultyId(facultyId);
        InstructorRegistrationPeriod saved = instructorRegistrationPeriodRepository.save(entity);
        return instructorRegistrationPeriodMapper.toResponseCreate(saved);
    }

    @Override
    public PaginationResponse<InstructorRegistrationPeriodResponse> findAll(int page, int pageSize, String sortBy, String sortDir, @Nullable String facultyId) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(direction, sortBy));

        Page<InstructorRegistrationPeriod> result;

        if (facultyId != null && !facultyId.isBlank()) {
            result = instructorRegistrationPeriodRepository.findAllByFacultyId(facultyId, pageable);
        } else {
            result = instructorRegistrationPeriodRepository.findAll(pageable);
        }

        Set<String> facultyIds = result.getContent()
                .stream()
                .map(InstructorRegistrationPeriod::getFacultyId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, Faculty> facultyMap = facultyRepository.findAllById(facultyIds)
                .stream()
                .collect(Collectors.toMap(Faculty::getId, Function.identity()));

        List<InstructorRegistrationPeriodResponse> data = result.getContent()
                .stream()
                .map(instructorRegistrationPeriodMapper::toResponse)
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
    public InstructorAssignmentPeriodResponse getLatestActivePeriodByFaculty(@Nullable String facultyId) {
        // Ưu tiên facultyId truyền vào, nếu null/blank thì lấy từ context
        String effectiveFacultyId = (facultyId == null || facultyId.isBlank())
                ? userContextUtil.getCurrentUserFacultyId()
                : facultyId;

        if (effectiveFacultyId == null || effectiveFacultyId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Không xác định được khoa của người dùng hiện tại.");
        }

        Instant now = Instant.now();

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodRepository
                .findFirstByEnabledTrueAndEndDateAfterAndFacultyIdOrderByStartDateDescCreatedAtDesc(now, effectiveFacultyId)
                .orElseThrow(() -> new NotFoundException(
                        "Không tìm thấy kỳ đăng ký hướng dẫn viên đang hoạt động cho khoa đã chỉ định."
                ));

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

    @Override
    public InstructorRegistrationPeriodUpdateResponse updatePeriod(InstructorRegistrationPeriodUpdateRequest request) {

        log.info("Updating instructor registration period with ID: {}", request.getId());
        InstructorRegistrationPeriod entity = instructorRegistrationPeriodRepository.findById(request.getId())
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

        InstructorRegistrationPeriod saved = instructorRegistrationPeriodRepository.save(entity);
        log.info("Successfully updated instructor registration period with ID: {}", request.getId());
        return instructorRegistrationPeriodMapper.toResponseUpdate(saved);
    }

    @Override
    public InstructorRegistrationPeriodCreateResponse appendInstructorsToPeriod(InstructorAppendInstructorsToPeriodRequest request) {
        log.info("Appending instructors to period with ID: {}", request.getId());

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodRepository.findById(request.getId())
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
        InstructorRegistrationPeriod saved = instructorRegistrationPeriodRepository.save(entity);
        log.info("Successfully appended instructors to period with ID: {}", request.getId());

        return instructorRegistrationPeriodMapper.toResponseCreate(saved);
    }


    @Override
    public InstructorAppendInstructorsToPeriodRequest removeInstructorsFromPeriod(InstructorRemoveInstructorsToPeriodRequest request) {
        log.info("Removing instructors from period with ID: {}", request.getId());

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));

        entity.getInstructorIds().remove(request.getInstructorId());

        InstructorRegistrationPeriod saved = instructorRegistrationPeriodRepository.save(entity);

        log.info("Successfully removed instructors from period with ID: {}", request.getId());

        InstructorAppendInstructorsToPeriodRequest response = new InstructorAppendInstructorsToPeriodRequest();
        response.setId(saved.getId());
        response.setInstructorIds(saved.getInstructorIds());
        return response;
    }

    @Override
    public PaginationResponse<InstructorSupervisorSummaryResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize) {
        InstructorRegistrationPeriod period = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đợt đăng ký giảng viên với id: " + periodId));
        List<String> instructorIds = period.getInstructorIds();
        PaginationResponse<String> pagedIds = paginationService.paginate(instructorIds, page, pageSize);
        List<InstructorSupervisorSummaryResponse> items = pagedIds.getItems().stream().map(instrId -> {
            var userResponse = studentServiceBlockingStub.fetcherUserById(
                FetcherUserByIdRequest.newBuilder().setId(instrId).build()
            );
            List<String> degrees = userResponse.getDegreesList().stream().toList();

            String facultyName = facultyRepository.findById(userResponse.getFacultyId())
                    .map(Faculty::getName)
                    .orElse("Unknown Faculty");

            return InstructorSupervisorSummaryResponse.builder()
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
