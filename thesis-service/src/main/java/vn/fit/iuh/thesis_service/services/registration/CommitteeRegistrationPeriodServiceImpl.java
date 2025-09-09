package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodResponse;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.mappers.registration.CommitteeRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

}
