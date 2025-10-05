package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.domain.registration.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.RegistrationPeriodClosedException;
import vn.fit.iuh.thesis_service.mappers.registration.InstructorRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.academic.ProgramRepository;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;
import vn.iuh.grpc.*;
import vn.fit.iuh.thesis_service.dtos.response.registration.SupervisorSummaryResponse;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.time.Instant;
import java.util.*;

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
    private final StudentRegistrationTransformationService transformationService;
    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub studentServiceBlockingStub;
    private final UserContextUtil userContextUtil;
    private final PaginationService paginationService;

    @Override
    public InstructorRegistrationPeriodCreateResponse createInstructorRegistrationPeriodForMaster(InstructorRegistrationPeriodCreateRequest request) {
        log.info("[CREATE-PERIOD] Creating instructor registration period for master, requestInstructorCount={}",
                request.getInstructorIds().size());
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

        Instant startDate = request.getStartDate();
        Instant endDate = request.getEndDate();

        List<InstructorRegistrationPeriod> existingPeriods = instructorRegistrationPeriodRepository.findByTimeOverlap(startDate, endDate);

        if (!existingPeriods.isEmpty()) {
            throw new ConflictException("Đã có đợt đăng ký trong khoảng thời gian này.");
        }

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodMapper.toEntity(request);
        entity.setEnabled(true);
        entity.setStartDate(request.getStartDate());
        entity.setEndDate(request.getEndDate());
        entity.setCohortId(request.getCohortId());
        entity.setMasterTrack(request.getMasterTrack());
        entity.setMajorId(request.getMajorId());
        entity.setCreatedAt(Instant.now());
        InstructorRegistrationPeriod saved = instructorRegistrationPeriodRepository.save(entity);
        log.info("[CREATE-PERIOD] Successfully created instructor registration period, periodId={}", saved.getId());
        return instructorRegistrationPeriodMapper.toResponseCreate(saved);
    }

    @Override
    public PaginationResponse<InstructorRegistrationPeriodResponse> findByMajorAndCohort(int page, int pageSize, String sortBy, String sortDir, String majorId, String cohortId) {
        log.info("[FIND-BY-MAJOR-AND-COHORT] Finding instructor registration periods by major and cohort, page={}, pageSize={}, sortBy={}, sortDir={}, majorId={}, cohortId={}",
                page, pageSize, sortBy, sortDir, majorId, cohortId);

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(direction, sortBy));

        Page<InstructorRegistrationPeriod> result = instructorRegistrationPeriodRepository.findByMajorIdAndCohortId(majorId, cohortId, pageable);

        List<InstructorRegistrationPeriodResponse> data = result.getContent()
                .stream()
                .map(instructorRegistrationPeriodMapper::toResponse)
                .toList();

        PaginationResponse<InstructorRegistrationPeriodResponse> response = new PaginationResponse<>(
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
    public InstructorRegistrationPeriodFindByIdResponse findById(String id, int page, int size) {
        log.info("[FIND-PERIOD-BY-ID] Finding supervisor registration period by ID, periodId={}, page={}, size={}", id, page, size);

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đăng ký giảng viên với ID: " + id));


        List<String> instructorIds = entity.getInstructorIds();
        PaginationResponse<String> paginatedInstructorIds = paginationService.paginate(instructorIds, page, size);

        List<InstructorRegistrationPeriodFindByIdResponse.InstructorInfo> instructorInfos =
                paginatedInstructorIds.getItems().stream()
                        .map(instrId -> {
                            FetcherUserByIdResponse user = studentServiceBlockingStub.fetcherUserById(
                                    FetcherUserByIdRequest.newBuilder().setId(instrId).build()
                            );
                            List<AcademicDegree> degrees = user.getDegreesList().stream()
                                    .map(AcademicDegree::valueOf)
                                    .toList();
                            InstructorRegistrationPeriodFindByIdResponse.InstructorInfo info = new InstructorRegistrationPeriodFindByIdResponse.InstructorInfo();
                            info.setId(user.getId());
                            info.setUsername(user.getUsername());
                            info.setFullName(user.getFullName());
                            info.setEmail(user.getEmail());
                            info.setFacultyId(user.getFacultyId());
                            info.setOrganization(user.getOrganization());
                            info.setPosition(user.getPosition());
                            info.setDegrees(degrees);
                            info.setIsInternal(user.getIsInternal());
                            info.setFacultyName(user.getFacultyName());
                            info.setEnabled(user.getEnabled());
                            info.setPhoneNumber(user.getPhoneNumber());
                            info.setMasterStudentCount(user.getMasterStudentCount());
                            info.setDoctoralStudentCount(user.getDoctoralStudentCount());
                            return info;
                        })
                        .toList();

        PaginationResponse<InstructorRegistrationPeriodFindByIdResponse.InstructorInfo> pagination =
                new PaginationResponse<>(
                        instructorInfos,
                        paginatedInstructorIds.getTotalElements(),
                        paginatedInstructorIds.getTotalPages(),
                        paginatedInstructorIds.getCurrentPage(),
                        paginatedInstructorIds.getPageSize()
                );

        InstructorRegistrationPeriodFindByIdResponse response =
                instructorRegistrationPeriodMapper.toResponseFindById(entity);
        response.setInstructors(pagination);

        log.info("[FIND-PERIOD-BY-ID] Found period with instructors, periodId={}, totalInstructors={}, currentPage={}, totalPages={}",
                id, pagination.getTotalElements(), pagination.getCurrentPage(), pagination.getTotalPages());
        return response;
    }

    @Override
    public SupervisorAssignmentPeriodResponse getLatestActivePeriodByFaculty() {
        log.info("[GET-LATEST-ACTIVE-PERIOD] Getting latest active period");

        Instant now = Instant.now();

        Optional<InstructorRegistrationPeriod> entityOpt = instructorRegistrationPeriodRepository
                .findFirstByEnabledTrueAndEndDateAfterOrderByStartDateDescCreatedAtDesc(now);

        if (entityOpt.isEmpty()) {
            log.info("[GET-LATEST-ACTIVE-PERIOD] No active registration period found");
            return null;
        }

        InstructorRegistrationPeriod entity = entityOpt.get();
        log.info("[GET-LATEST-ACTIVE-PERIOD] Found active registration period, periodId={}, instructorCount={}",
                entity.getId(), entity.getInstructorIds().size());

        List<SupervisorAssignmentPeriodResponse.SupervisorInfo> supervisorInfos = entity.getInstructorIds().stream()
                .map(transformationService::buildSupervisorInfoForAssignmentPeriod)
                .toList();

        SupervisorAssignmentPeriodResponse response = instructorRegistrationPeriodMapper.toAssignmentPeriodResponse(entity);
        response.setSupervisorInfos(supervisorInfos);

        log.info("[GET-LATEST-ACTIVE-PERIOD] Returning active period with instructors, periodId={}, instructorCount={}",
                entity.getId(), supervisorInfos.size());
        return response;
    }

    @Override
    public InstructorRegistrationPeriodUpdateResponse updatePeriod(InstructorRegistrationPeriodUpdateRequest request) {
        log.info("[UPDATE-PERIOD] Updating supervisor registration period, periodId={}, enabled={}", request.getId(), request.isEnabled());

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));
        if (!entity.isEnabled()) {
            log.warn("[UPDATE-PERIOD] Update request rejected - period already closed, periodId={}", request.getId());
            throw new RegistrationPeriodClosedException("Không thể cập nhật khi đợt đăng ký đã bị đóng.");
        }
        entity.setName(request.getName());
        entity.setEnabled(request.isEnabled());
        entity.setStartDate(request.getStartDate());
        entity.setEndDate(request.getEndDate());
        entity.setDescription(request.getDescription());


        InstructorRegistrationPeriod saved = instructorRegistrationPeriodRepository.save(entity);
        log.info("[UPDATE-PERIOD] Successfully updated supervisor registration period, periodId={}", request.getId());
        return instructorRegistrationPeriodMapper.toResponseUpdate(saved);
    }

    @Override
    public InstructorRegistrationPeriodCreateResponse appendInstructorsToPeriod(InstructorAppendInstructorsToPeriodRequest request) {
        log.info("[APPEND-INSTRUCTORS] Appending instructors to period, periodId={}, instructorCount={}",
                request.getId(), request.getInstructorIds().size());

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
            log.error("[APPEND-INSTRUCTORS] Invalid instructor IDs found, periodId={}, invalidIds={}", request.getId(), invalidUserIds);
            throw new NotFoundException("Không tìm thấy giảng viên với ID: " + String.join(", ", invalidUserIds));
        }


        entity.getInstructorIds().addAll(userIds);
        InstructorRegistrationPeriod saved = instructorRegistrationPeriodRepository.save(entity);
        log.info("[APPEND-INSTRUCTORS] Successfully appended instructors to period, periodId={}, totalInstructors={}",
                request.getId(), saved.getInstructorIds().size());

        return instructorRegistrationPeriodMapper.toResponseCreate(saved);
    }

    @Override
    public InstructorAppendInstructorsToPeriodRequest removeInstructorsFromPeriod(InstructorRemoveInstructorsToPeriodRequest request) {
        log.info("[REMOVE-INSTRUCTORS] Removing instructors from period, periodId={}, instructorCount={}",
                request.getId(), request.getInstructorIds() == null ? 0 : request.getInstructorIds().size());

        InstructorRegistrationPeriod entity = instructorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));

        List<String> toRemove = request.getInstructorIds();
        if (toRemove != null && !toRemove.isEmpty()) {
            int before = entity.getInstructorIds().size();
            entity.getInstructorIds().removeAll(toRemove);
            int after = entity.getInstructorIds().size();
            log.info("[REMOVE-INSTRUCTORS] Removed instructors, periodId={}, removedCount={}, totalInstructors={}",
                    request.getId(), (before - after), after);
        } else {
            log.warn("[REMOVE-INSTRUCTORS] Empty instructorIds provided, periodId={}", request.getId());
        }

        InstructorRegistrationPeriod saved = instructorRegistrationPeriodRepository.save(entity);

        InstructorAppendInstructorsToPeriodRequest response = new InstructorAppendInstructorsToPeriodRequest();
        response.setId(saved.getId());
        response.setInstructorIds(saved.getInstructorIds());
        return response;
    }

    @Override
    public PaginationResponse<SupervisorSummaryResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize) {
        log.info("[GET-SUPERVISORS-WITH-COUNTS] Getting supervisors with student counts for period, periodId={}, page={}, pageSize={}",
                periodId, page, pageSize);

        InstructorRegistrationPeriod period = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đợt đăng ký giảng viên với id: " + periodId));

        List<String> instructorIds = period.getInstructorIds();
        PaginationResponse<String> pagedIds = paginationService.paginate(instructorIds, page, pageSize);

        List<SupervisorSummaryResponse> items = pagedIds.getItems().stream()
                .map(transformationService::buildSupervisorSummary)
                .toList();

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