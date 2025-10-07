package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteePeriodStudentResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodResponse;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.registration.CommitteeRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.academic.ClassGroupRepository;
import vn.fit.iuh.thesis_service.repositories.academic.FacultyRepository;
import vn.fit.iuh.thesis_service.repositories.academic.MajorRepository;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.iuh.grpc.FetcherUserByIdRequest;
import vn.iuh.grpc.FetcherUserByIdResponse;
import vn.iuh.grpc.StudentServiceGrpc;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRegistrationPeriodServiceImpl.java
 * @date 9/7/2025 5:28 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeRegistrationPeriodServiceImpl implements CommitteeRegistrationPeriodService {
    private final CommitteeRegistrationPeriodRepository committeeRegistrationPeriodRepository;
    private final CommitteeRegistrationPeriodMapper committeeRegistrationPeriodMapper;
    private final PaginationService paginationService;
    private final MajorRepository majorRepository;
    private final ClassGroupRepository classGroupRepository;
    private final FacultyRepository facultyRepository;

    @GrpcClient("identity-service")
    private StudentServiceGrpc.StudentServiceBlockingStub userGrpcClientStudentServiceBlockingStub;

    @Override
    @Transactional
    public CommitteeRegistrationPeriodCreateResponse create(CommitteeRegistrationPeriodCreateRequest request) {
        log.info("[CREATE-COMMITTEE-PERIOD] Creating committee period, name={}, type={}, degreeLevel={}, majorId={}",
                request.getName(), request.getType(), request.getDegreeLevel(), request.getMajorId());

        Instant start = request.getStartDate();
        Instant end = request.getEndDate();
        if (start == null || end == null || !end.isAfter(start)) {
            log.warn("[CREATE-COMMITTEE-PERIOD] Invalid date range, startDate={}, endDate={}", start, end);
            throw new IllegalArgumentException("endDate must be after startDate");
        }

        List<CommitteeRegistrationPeriod> overlaps = committeeRegistrationPeriodRepository.findByTimeOverlap(
                request.getType(), request.getDegreeLevel(), request.getMajorId(), start, end);
        if (!overlaps.isEmpty()) {
            log.warn("[CREATE-COMMITTEE-PERIOD] Overlap detected for scope type={}, degreeLevel={}, majorId={}, startDate={}, endDate={}",
                    request.getType(), request.getDegreeLevel(), request.getMajorId(), start, end);
            throw new ConflictException("Đã có đợt trong khoảng thời gian này");
        }

        try {
            log.debug("[CREATE-COMMITTEE-PERIOD] Mapping request to entity, name={}", request.getName());
            CommitteeRegistrationPeriod entity = committeeRegistrationPeriodMapper.toEntity(request);
            if (request.getEnabled() == null) {
                entity.setEnabled(true);
            } else {
                entity.setEnabled(request.getEnabled());
            }

            CommitteeRegistrationPeriod saved = committeeRegistrationPeriodRepository.save(entity);
            CommitteeRegistrationPeriodCreateResponse response = committeeRegistrationPeriodMapper.toCreateResponse(saved);

            log.info("[CREATE-COMMITTEE-PERIOD] Successfully created committee period, id={}, name={}, enabled={}",
                    response.getId(), response.getName(), response.getEnabled());
            return response;
        } catch (Exception e) {
            log.error("[CREATE-COMMITTEE-PERIOD] Failed to create committee period, name={}, error={}",
                    request.getName(), e.getMessage());
            throw new RuntimeException("Không thể tạo đợt hội đồng", e);
        }
    }

    @Override
    @Transactional
    public CommitteeRegistrationPeriodCreateResponse update(String id, CommitteeRegistrationPeriodCreateRequest request) {
        log.info("[UPDATE-COMMITTEE-PERIOD] id={}, name={}, type={}, degreeLevel={}, majorId={}",
                id, request.getName(), request.getType(), request.getDegreeLevel(), request.getMajorId());

        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[UPDATE-COMMITTEE-PERIOD] Not found, id={}", id);
                    return new NotFoundException("Không tìm thấy đợt hội đồng: " + id);
                });

        Instant startDate = request.getStartDate();
        Instant endDate = request.getEndDate();
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            log.warn("[UPDATE-COMMITTEE-PERIOD] Invalid date range, start={}, end={}", startDate, endDate);
            throw new IllegalArgumentException("endDate must be after startDate");
        }

        boolean scopeChanged =
                period.getType() != request.getType()
                        || period.getDegreeLevel() != request.getDegreeLevel()
                        || !Objects.equals(period.getMajorId(), request.getMajorId())
                        || !Objects.equals(period.getStartDate(), startDate)
                        || !Objects.equals(period.getEndDate(), endDate);

        if (scopeChanged) {
            List<CommitteeRegistrationPeriod> overlaps = committeeRegistrationPeriodRepository.findByTimeOverlap(
                    request.getType(), request.getDegreeLevel(), request.getMajorId(), startDate, endDate);
            boolean hasConflict = overlaps.stream().anyMatch(p -> !p.getId().equals(id));
            if (hasConflict) {
                log.warn("[UPDATE-COMMITTEE-PERIOD] Overlap detected, type={}, degreeLevel={}, majorId={}, start={}, end={}",
                        request.getType(), request.getDegreeLevel(), request.getMajorId(), startDate, endDate);
                throw new ConflictException("Đã có đợt trong khoảng thời gian này");
            }
        }

        period.setName(request.getName());
        period.setType(request.getType());
        period.setDegreeLevel(request.getDegreeLevel());
        period.setMasterTrack(request.getMasterTrack());
        period.setMajorId(request.getMajorId());
        period.setStartDate(startDate);
        period.setEndDate(endDate);
        period.setDescription(request.getDescription());
        if (request.getEnabled() != null) {
            period.setEnabled(request.getEnabled());
        }

        CommitteeRegistrationPeriod updated = committeeRegistrationPeriodRepository.save(period);
        CommitteeRegistrationPeriodCreateResponse response = committeeRegistrationPeriodMapper.toCreateResponse(updated);

        log.info("[UPDATE-COMMITTEE-PERIOD] Updated successfully, id={}, name={}, enabled={}",
                response.getId(), response.getName(), response.getEnabled());
        return response;
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE-COMMITTEE-PERIOD] id={}", id);

        if (!committeeRegistrationPeriodRepository.existsById(id)) {
            log.error("[DELETE-COMMITTEE-PERIOD] Not found, id={}", id);
            throw new NotFoundException("Không tìm thấy đợt hội đồng: " + id);
        }

        try {
            committeeRegistrationPeriodRepository.deleteById(id);
            log.info("[DELETE-COMMITTEE-PERIOD] Deleted successfully, id={}", id);
        } catch (Exception e) {
            log.error("[DELETE-COMMITTEE-PERIOD] Delete failed, id={}, error={}", id, e.getMessage());
            throw new RuntimeException("Không thể xoá đợt hội đồng", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeRegistrationPeriodResponse findById(String id) {
        log.info("[FIND-COMMITTEE-PERIOD-BY-ID] id={}", id);

        CommitteeRegistrationPeriodResponse response = committeeRegistrationPeriodRepository.findById(id)
                .map(committeeRegistrationPeriodMapper::toResponse)
                .orElseThrow(() -> {
                    log.error("[FIND-COMMITTEE-PERIOD-BY-ID] Not found, id={}", id);
                    return new NotFoundException("Không tìm thấy đợt hội đồng: " + id);
                });

        log.info("[FIND-COMMITTEE-PERIOD-BY-ID] Found, id={}, name={}", response.getId(), response.getName());
        return response;
    }

    @Override
    @Transactional
    public void addStudentToPeriod(String periodId, String studentId) {
        log.info("[ADD-STUDENT-TO-PERIOD] periodId={}, studentId={}", periodId, studentId);

        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> {
                    log.error("[ADD-STUDENT-TO-PERIOD] Period not found, periodId={}", periodId);
                    return new NotFoundException("Không tìm thấy đợt hội đồng: " + periodId);
                });

        if (period.getStudentIds() == null) {
            period.setStudentIds(new ArrayList<>());
        }

        if (!period.getStudentIds().contains(studentId)) {
            period.getStudentIds().add(studentId);
            committeeRegistrationPeriodRepository.save(period);
            log.info("[ADD-STUDENT-TO-PERIOD] Added successfully, periodId={}, totalStudents={}",
                    periodId, period.getStudentIds().size());
        } else {
            log.info("[ADD-STUDENT-TO-PERIOD] Student already exists in period, periodId={}, studentId={}", periodId, studentId);
        }
    }

    @Override
    @Transactional
    public void removeStudentFromPeriod(String periodId, String studentId) {
        log.info("[REMOVE-STUDENT-FROM-PERIOD] periodId={}, studentId={}", periodId, studentId);

        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> {
                    log.error("[REMOVE-STUDENT-FROM-PERIOD] Period not found, periodId={}", periodId);
                    return new NotFoundException("Không tìm thấy đợt hội đồng: " + periodId);
                });

        if (period.getStudentIds() != null && period.getStudentIds().remove(studentId)) {
            committeeRegistrationPeriodRepository.save(period);
            log.info("[REMOVE-STUDENT-FROM-PERIOD] Removed successfully, periodId={}, totalStudents={}",
                    periodId, period.getStudentIds().size());
        } else {
            log.info("[REMOVE-STUDENT-FROM-PERIOD] Student not in period, periodId={}, studentId={}", periodId, studentId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CommitteeRegistrationPeriodResponse> searchPeriods(
            int page, int pageSize, String sortBy, String sortDir,
            String majorId, DegreeLevel degreeLevel, CommitteeType type, MasterTrack masterTrack) {

        log.info("[SEARCH-COMMITTEE-PERIODS] page={}, pageSize={}, sortBy={}, sortDir={}, majorId={}, degreeLevel={}, type={}, masterTrack={}",
                page, pageSize, sortBy, sortDir, majorId, degreeLevel, type, masterTrack);

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), pageSize, Sort.by(direction, sortBy));

        Page<CommitteeRegistrationPeriod> periodPage;
        boolean useTrack = degreeLevel == DegreeLevel.MASTER && masterTrack != null;

        if (useTrack) {
            periodPage = committeeRegistrationPeriodRepository
                    .findAllByDegreeLevelAndTypeAndMasterTrackAndMajorId(degreeLevel, type, masterTrack, majorId, pageable);
        } else {
            periodPage = committeeRegistrationPeriodRepository
                    .findAllByDegreeLevelAndTypeAndMajorId(degreeLevel, type, majorId, pageable);
        }

        Page<CommitteeRegistrationPeriodResponse> mapped = periodPage.map(committeeRegistrationPeriodMapper::toResponse);
        return paginationService.paginate(mapped);
    }
    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CommitteePeriodStudentResponse> getStudents(String periodId, int page, int pageSize, String search) {
        log.info("[COMMITTEE-PERIOD-STUDENTS] periodId={}, page={}, pageSize={}, search={}", periodId, page, pageSize, search);

        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new ResourceNotFoundException("Committee Registration Period", "id", periodId));

        List<String> studentIds = Optional.ofNullable(period.getStudentIds()).orElseGet(ArrayList::new);
        if (studentIds.isEmpty()) {
            log.info("[COMMITTEE-PERIOD-STUDENTS] No students in period, periodId={}", periodId);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        Map<String, FetcherUserByIdResponse> userById = new HashMap<>();
        for (String sid : studentIds) {
            try {
                FetcherUserByIdResponse u = userGrpcClientStudentServiceBlockingStub.fetcherUserById(
                        FetcherUserByIdRequest.newBuilder().setId(sid).build()
                );
                userById.put(sid, u);
            } catch (Exception e) {
                log.warn("[COMMITTEE-PERIOD-STUDENTS] Failed to fetch user via gRPC, studentId={}, error={}", sid, e.getMessage());
            }
        }
        log.debug("[COMMITTEE-PERIOD-STUDENTS] gRPC fetched {}/{} users", userById.size(), studentIds.size());

        Set<String> majorIds = userById.values().stream()
                .map(FetcherUserByIdResponse::getMajorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<String> classGroupIds = userById.values().stream()
                .map(FetcherUserByIdResponse::getClassGroupId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<String> facultyIds = userById.values().stream()
                .map(FetcherUserByIdResponse::getFacultyId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, String> majorNameById = majorRepository.findAllById(majorIds).stream()
                .collect(Collectors.toMap(m -> m.getId(), m -> m.getName()));

        Map<String, String> classGroupCodeById = classGroupRepository.findAllById(classGroupIds).stream()
                .collect(Collectors.toMap(c -> c.getId(), c -> c.getCode()));

        Map<String, String> facultyNameById = facultyRepository.findAllById(facultyIds).stream()
                .collect(Collectors.toMap(f -> f.getId(), f -> f.getName()));

        List<CommitteePeriodStudentResponse> enriched = studentIds.stream().map(id -> {
            FetcherUserByIdResponse u = userById.get(id);
            String majorName = (u == null || u.getMajorId() == null) ? null : majorNameById.get(u.getMajorId());
            String classGroup = (u == null || u.getClassGroupId() == null) ? null : classGroupCodeById.get(u.getClassGroupId());
            String facultyName = (u == null || u.getFacultyId() == null) ? null : facultyNameById.get(u.getFacultyId());
            return CommitteePeriodStudentResponse.builder()
                    .id(id)
                    .personCode(u != null ? u.getUsername() : null)
                    .fullName(u != null ? u.getFullName() : null)
                    .email(u != null ? u.getEmail() : null)
                    .facultyName(facultyName)
                    .majorName(majorName)
                    .classGroup(classGroup)
                    .build();
        }).collect(Collectors.toList());

        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            enriched = enriched.stream()
                    .filter(s -> (s.getId() != null && s.getId().toLowerCase().contains(q))
                            || (s.getPersonCode() != null && s.getPersonCode().toLowerCase().contains(q))
                            || (s.getFullName() != null && s.getFullName().toLowerCase().contains(q)))
                    .collect(Collectors.toList());
        }

        return paginationService.paginate(enriched, page, pageSize);
    }

}
