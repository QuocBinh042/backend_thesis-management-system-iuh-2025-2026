package vn.fit.iuh.thesis_service.services.registration;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeApproval;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeRegistrationPeriod;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.ActiveCommitteePeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeApprovalDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodCreateResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeRegistrationPeriodSelectOptionsResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentApprovalDetailResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.StudentAssignTopicInstructorResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentRegistrationDetailResponse;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.registration.CommitteeRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeApprovalRepository;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorAssignmentRepository;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.UserTransformationService;
import vn.fit.iuh.thesis_service.utils.UserContextUtil;
import vn.iuh.grpc.FetcherUserByIdResponse;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRegistrationPeriodServiceImpl.java
 * @date 9/7/2025 5:28 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Log4j2
@Service
@RequiredArgsConstructor
public class CommitteeRegistrationPeriodServiceImpl implements CommitteeRegistrationPeriodService {
    private final CommitteeRegistrationPeriodRepository committeeRegistrationPeriodRepository;
    private final CommitteeRegistrationPeriodMapper committeeRegistrationPeriodMapper;
    private final PaginationService paginationService;
    private final UserTransformationService transformationService;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final CommitteeRepository committeeRepository;
    private final CommitteeApprovalRepository committeeApprovalRepository;
    private final InstructorAssignmentRepository instructorAssignmentRepository;
    private final UserContextUtil userContextUtil;

    @Override
    @Transactional
    public CommitteeRegistrationPeriodCreateResponse create(CommitteeRegistrationPeriodCreateRequest request) {
        log.info("[CREATE] name={}, type={}, majorId={}, cohortId={}",
                request.getName(), request.getType(), request.getMajorId(), request.getCohortId());

        Instant startDate = request.getStartDate();
        Instant endDate = request.getEndDate();
        validateDateRange(startDate, endDate);
        
        boolean hasOverlap;
        if (request.getMasterTrack() != null) {
            hasOverlap = committeeRegistrationPeriodRepository
                    .existsByTypeAndMasterTrackAndMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThan(
                            request.getType(), request.getMasterTrack(), request.getMajorId(), 
                            request.getCohortId(), endDate, startDate);
        } else {
            hasOverlap = committeeRegistrationPeriodRepository
                    .existsByTypeAndMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThan(
                            request.getType(), request.getMajorId(), request.getCohortId(), endDate, startDate);
        }
        
        if (hasOverlap) {
            throw new ConflictException("Đã có đợt trong khoảng thời gian này");
        }

        CommitteeRegistrationPeriod entity = committeeRegistrationPeriodMapper.toEntity(request);
        entity.setEnabled(request.getEnabled() == null || request.getEnabled());
        entity.setCohortId(request.getCohortId());

        CommitteeRegistrationPeriod saved = committeeRegistrationPeriodRepository.save(entity);
        CommitteeRegistrationPeriodCreateResponse response = committeeRegistrationPeriodMapper.toCreateResponse(saved);
        log.info("[CREATE] success id={}", response.getId());
        return response;
    }

    @Override
    @Transactional
    public CommitteeRegistrationPeriodCreateResponse update(String id, CommitteeRegistrationPeriodCreateRequest request) {
        log.info("[UPDATE] id={}, name={}, type={}, majorId={}, cohortId={}",
                id, request.getName(), request.getType(), request.getMajorId(), request.getCohortId());

        CommitteeRegistrationPeriod committeePeriod = committeeRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[UPDATE] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy đợt: " + id);
                });
        Instant startDate = request.getStartDate();
        Instant endDate = request.getEndDate();
        validateDateRange(startDate, endDate);

        boolean isEnabling = request.getEnabled() != null && request.getEnabled() && !committeePeriod.getEnabled();
        
        if (request.getEnabled() != null && request.getEnabled()) {
            Instant now = Instant.now();
            if (endDate.isBefore(now) || endDate.equals(now)) {
                log.warn("[UPDATE] cannot_enable_expired_period id={}, endDate={}, now={}", id, endDate, now);
                throw new ConflictException("Không thể mở đợt đã hết hạn. Ngày kết thúc phải sau ngày hiện tại");
            }
        }

        boolean scopeChanged = hasScopeChanged(committeePeriod, request, startDate, endDate);
        
        if (scopeChanged || isEnabling) {
            boolean hasOverlap;
            if (request.getMasterTrack() != null) {
                hasOverlap = committeeRegistrationPeriodRepository
                        .existsByTypeAndMasterTrackAndMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
                                request.getType(), request.getMasterTrack(), request.getMajorId(), 
                                request.getCohortId(), endDate, startDate, id);
            } else {
                hasOverlap = committeeRegistrationPeriodRepository
                        .existsByTypeAndMajorIdAndCohortIdAndEnabledTrueAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
                                request.getType(), request.getMajorId(), request.getCohortId(), endDate, startDate, id);
            }
            
            if (hasOverlap) {
                throw new ConflictException("Đã có đợt trong khoảng thời gian này");
            }
        }

        committeeRegistrationPeriodMapper.updateEntity(committeePeriod, request);

        CommitteeRegistrationPeriod updated = committeeRegistrationPeriodRepository.save(committeePeriod);
        CommitteeRegistrationPeriodCreateResponse response = committeeRegistrationPeriodMapper.toCreateResponse(updated);
        log.info("[UPDATE] success id={}", response.getId());
        return response;
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE] id={}", id);

        if (!committeeRegistrationPeriodRepository.existsById(id)) {
            log.error("[DELETE] not_found id={}", id);
            throw new NotFoundException("Không tìm thấy đợt: " + id);
        }

        try {
            committeeRegistrationPeriodRepository.deleteById(id);
            log.info("[DELETE] success id={}", id);
        } catch (Exception e) {
            log.error("[DELETE] failed id={}, error={}", id, e.getMessage());
            throw new RuntimeException("Không thể xoá đợt", e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeRegistrationPeriodResponse findById(String id) {
        log.info("[FIND-BY-ID] id={}", id);

        CommitteeRegistrationPeriodResponse response = committeeRegistrationPeriodRepository.findById(id)
                .map(committeeRegistrationPeriodMapper::toResponse)
                .orElseThrow(() -> {
                    log.error("[FIND-BY-ID] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy đợt: " + id);
                });

        log.info("[FIND-BY-ID] success id={}", response.getId());
        return response;
    }

    @Override
    @Transactional
    public void addStudentToPeriod(String id, String studentId) {
        log.info("[ADD-STUDENT] id={}, studentId={}", id, studentId);

        CommitteeRegistrationPeriod committeePeriod = committeeRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[ADD-STUDENT] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy đợt: " + id);
                });
        if (committeePeriod.getStudentIds() == null) {
            committeePeriod.setStudentIds(new ArrayList<>());
        }
        if (committeePeriod.getStudentIds().contains(studentId)) {
            log.info("[ADD-STUDENT] existed id={}, studentId={}", id, studentId);
            return;
        }
        committeePeriod.getStudentIds().add(studentId);
        committeeRegistrationPeriodRepository.save(committeePeriod);
        log.info("[ADD-STUDENT] success id={}, total={}", id, committeePeriod.getStudentIds().size());
    }

    @Override
    @Transactional
    public void removeStudentFromPeriod(String id, String studentId) {
        log.info("[REMOVE-STUDENT] id={}, studentId={}", id, studentId);

        CommitteeRegistrationPeriod committeePeriod = committeeRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("[REMOVE-STUDENT] not_found id={}", id);
                    return new NotFoundException("Không tìm thấy đợt: " + id);
                });
        if (committeePeriod.getStudentIds() == null || !committeePeriod.getStudentIds().remove(studentId)) {
            log.info("[REMOVE-STUDENT] not_in_period id={}, studentId={}", id, studentId);
            return;
        }
        committeeRegistrationPeriodRepository.save(committeePeriod);
        log.info("[REMOVE-STUDENT] success id={}, total={}", id, committeePeriod.getStudentIds().size());
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CommitteeRegistrationPeriodResponse> searchPeriods(
            int page, int pageSize, String sortBy, String sortDir,
            String majorId, String cohortId, CommitteeType type, MasterTrack masterTrack) {

        log.info("[SEARCH] page={}, size={}, sortBy={}, sortDir={}, majorId={}, cohortId={}, type={}, track={}",
                page, pageSize, sortBy, sortDir, majorId, cohortId, type, masterTrack);

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), pageSize, Sort.by(direction, sortBy));

        Page<CommitteeRegistrationPeriod> periodPage;
        boolean useTrack = masterTrack != null;

        if (useTrack) {
            periodPage = committeeRegistrationPeriodRepository
                    .findAllByTypeAndMasterTrackAndMajorIdAndCohortId(type, masterTrack, majorId, cohortId, pageable);
        } else {
            periodPage = committeeRegistrationPeriodRepository
                    .findAllByTypeAndMajorIdAndCohortId(type, majorId, cohortId, pageable);
        }

        Page<CommitteeRegistrationPeriodResponse> responsePage = periodPage.map(committeeRegistrationPeriodMapper::toResponse);
        return paginationService.paginate(responsePage);
    }
    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentInfoResponse> getStudents(String id, int page, int pageSize, String search) {
        log.info("[STUDENTS] id={}, page={}, size={}, q={}", id, page, pageSize, search);

        if (!committeeRegistrationPeriodRepository.existsById(id)) {
            throw new ResourceNotFoundException("Committee Registration Period", "id", id);
        }

        List<String> studentIds = getApprovedStudentIds(id);
        if (studentIds.isEmpty()) {
            log.info("[STUDENTS] empty id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        List<StudentInfoResponse> enriched = studentIds.stream()
                .map(transformationService::getStudentInfoById)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            enriched = enriched.stream()
                    .filter(s -> s.getId().toLowerCase().contains(q)
                            || s.getPersonCode().toLowerCase().contains(q)
                            || s.getFullName().toLowerCase().contains(q))
                    .collect(Collectors.toList());
        }

        return paginationService.paginate(enriched, page, pageSize);
    }

    @Override
    public List<CommitteeRegistrationPeriodSelectOptionsResponse> findSelectOptionsByMajorAndCohort(String majorId, String cohortId, CommitteeType type) {
        List<CommitteeRegistrationPeriod> periods = committeeRegistrationPeriodRepository
                .findByMajorIdAndCohortId(majorId, cohortId);

        periods.sort(Comparator.comparing(CommitteeRegistrationPeriod::getCreatedAt,
                Comparator.nullsLast(Comparator.naturalOrder())).reversed());

        return periods.stream()
                .filter(p -> p.getType() == type)
                .map(p -> new CommitteeRegistrationPeriodSelectOptionsResponse(p.getId(), p.getName()))
                .toList();
    }

    private void validateDateRange(Instant startDate, Instant endDate) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            log.warn("[VALIDATION] invalid_date_range start={}, end={}", startDate, endDate);
            throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu");
        }
    }

    private boolean hasScopeChanged(CommitteeRegistrationPeriod current,
                                    CommitteeRegistrationPeriodCreateRequest request,
                                    Instant newStartDate,
                                    Instant newEndDate) {
        return current.getType() != request.getType()
                || !Objects.equals(current.getMajorId(), request.getMajorId())
                || !Objects.equals(current.getCohortId(), request.getCohortId())
                || !Objects.equals(current.getMasterTrack(), request.getMasterTrack())
                || !Objects.equals(current.getStartDate(), newStartDate)
                || !Objects.equals(current.getEndDate(), newEndDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getStudentIdsById(String id) {
        log.info("[GET-STUDENT-IDS] Getting student IDs for id={}", id);

        if (!committeeRegistrationPeriodRepository.existsById(id)) {
            throw new ResourceNotFoundException("CommitteeRegistrationPeriod", "id", id);
        }

        List<String> studentIds = getApprovedStudentIds(id);

        log.info("[GET-STUDENT-IDS] Found {} students for id={}", studentIds.size(), id);
        return studentIds;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentRegistrationDetailResponse> getStudentDetailsById(String id) {
        log.info("[GET-STUDENT-DETAILS] Getting student details for id={}", id);
        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeRegistrationPeriod", "id", id));

        List<String> studentIds = getApprovedStudentIds(id);
        if (studentIds == null || studentIds.isEmpty()) {
            log.info("[GET-STUDENT-DETAILS] No student IDs found in period id={}", id);
            return new ArrayList<>();
        }

        log.info("[GET-STUDENT-DETAILS] Found {} approved student IDs in period id={}", studentIds.size(), id);

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentIds)
                .stream()
                .filter(registration -> id.equals(registration.getRegistrationPeriodId()))
                .collect(Collectors.toList());

        if (registrations.isEmpty()) {
            log.info("[GET-STUDENT-DETAILS] No registrations found for student IDs in period id={}", id);
            return new ArrayList<>();
        }

        log.info("[GET-STUDENT-DETAILS] Found {} registrations for student IDs in period id={}", registrations.size(), id);

        List<StudentRegistrationDetailResponse> studentDetails = registrations.stream()
                .map(transformationService::buildStudentRegistrationDetailResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        log.info("[GET-STUDENT-DETAILS] Retrieved {} student details for id={}", studentDetails.size(), id);
        return studentDetails;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentRegistrationDetailResponse> getStudentRegistrationDetailsById(
            String id,
            int page,
            int pageSize,
            String search) {
        List<String> approvedStudentIds = getApprovedStudentIds(id);
        
        if (approvedStudentIds.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        Set<String> studentsAlreadyInAnyCommittee = committeeRepository.findByPeriodId(id)
                .stream()
                .map(c -> Optional.ofNullable(c.getStudentIds()).orElseGet(ArrayList::new))
                .flatMap(List::stream)
                .collect(Collectors.toSet());

        List<String> studentsAvailableForAssignment = approvedStudentIds.stream()
                .filter(studentId -> !studentsAlreadyInAnyCommittee.contains(studentId))
                .toList();

        if (studentsAvailableForAssignment.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentsAvailableForAssignment);

        if (registrations.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        List<StudentRegistrationDetailResponse> mapped = registrations.stream()
                .map(transformationService::buildStudentRegistrationDetailResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (search != null && !search.trim().isEmpty()) {
            String q = search.trim().toLowerCase();
            mapped = mapped.stream()
                    .filter(s ->
                            (s.getFullName() != null && s.getFullName().toLowerCase().contains(q)) ||
                            (s.getPersonCode() != null && s.getPersonCode().toLowerCase().contains(q))
                    )
                    .collect(Collectors.toList());
        }

        return paginationService.paginate(mapped, page, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentRegistrationDetailResponse> getAvailableStudentRegistrationDetailsById(
            String periodId,
            String excludeCommitteeId,
            int page,
            int pageSize,
            String search) {
        if (periodId == null || periodId.trim().isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeRegistrationPeriod", "id", periodId));
        
        List<String> approvedStudentIds = getApprovedStudentIds(periodId);
        
        if (approvedStudentIds.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        Set<String> studentsAlreadyInAnyCommittee = committeeRepository.findByPeriodId(periodId)
                .stream()
                .map(c -> Optional.ofNullable(c.getStudentIds()).orElseGet(ArrayList::new))
                .flatMap(List::stream)
                .collect(Collectors.toSet());

        List<String> studentsAvailableForAssignment = approvedStudentIds.stream()
                .filter(studentId -> !studentsAlreadyInAnyCommittee.contains(studentId))
                .toList();

        if (studentsAvailableForAssignment.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentsAvailableForAssignment);

        if (registrations.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        List<StudentRegistrationDetailResponse> mapped = registrations.stream()
                .map(transformationService::buildStudentRegistrationDetailResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        if (search != null && !search.trim().isEmpty()) {
            String q = search.trim().toLowerCase();
            mapped = mapped.stream()
                    .filter(s ->
                            (s.getFullName() != null && s.getFullName().toLowerCase().contains(q)) ||
                            (s.getPersonCode() != null && s.getPersonCode().toLowerCase().contains(q))
                    )
                    .collect(Collectors.toList());
        }
        
        return paginationService.paginate(mapped, page, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentApprovalDetailResponse> getStudentApprovalsById(
            String id,
            int page,
            int pageSize,
            String search) {
        log.info("[GET-STUDENT-APPROVALS] Getting student approvals for periodId={}, page={}, pageSize={}, search={}", 
                id, page, pageSize, search);
        
        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeRegistrationPeriod", "id", id));

        List<String> studentIds = period.getStudentIds();
        if (studentIds == null || studentIds.isEmpty()) {
            log.info("[GET-STUDENT-APPROVALS] No student IDs found in period id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        log.info("[GET-STUDENT-APPROVALS] Found {} student IDs in period id={}", studentIds.size(), id);

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentIds);

        if (registrations.isEmpty()) {
            log.info("[GET-STUDENT-APPROVALS] No registrations found for student IDs in period id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        log.info("[GET-STUDENT-APPROVALS] Found {} registrations for period id={}", registrations.size(), id);

        List<CommitteeApproval> approvals = committeeApprovalRepository.findByPeriodId(id);
        log.info("[GET-STUDENT-APPROVALS] Found {} approvals for period id={}", approvals.size(), id);

        List<StudentApprovalDetailResponse> studentApprovals = registrations.stream()
                .map(registration -> {
                    StudentApprovalDetailResponse studentDetail = transformationService
                            .buildStudentApprovalDetailResponse(registration);
                    
                    if (studentDetail != null) {
                        Optional<CommitteeApproval> approvalOpt = approvals.stream()
                                .filter(a -> a.getStudentId().equals(registration.getStudentId()))
                                .findFirst();
                        
                        if (approvalOpt.isPresent()) {
                            CommitteeApproval approval = approvalOpt.get();
                            studentDetail.setApprovalId(approval.getId());
                            studentDetail.setApprovalStatus(approval.getStatus());
                            studentDetail.setApprovalHistory(approval.getHistory());
                        }
                    }
                    
                    return studentDetail;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (search != null && !search.trim().isEmpty()) {
            String q = search.trim().toLowerCase();
            studentApprovals = studentApprovals.stream()
                    .filter(s ->
                            (s.getFullName() != null && s.getFullName().toLowerCase().contains(q)) ||
                            (s.getPersonCode() != null && s.getPersonCode().toLowerCase().contains(q))
                    )
                    .collect(Collectors.toList());
        }

        log.info("[GET-STUDENT-APPROVALS] Retrieved {} student approvals for period id={}", 
                studentApprovals.size(), id);
        
        return paginationService.paginate(studentApprovals, page, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public ActiveCommitteePeriodResponse getActiveCommitteePeriodForCurrentStudent(CommitteeType type) {
        log.info("[GET-ACTIVE-PERIOD] Getting active period for current student, type={}", type);
        
        FetcherUserByIdResponse currentUserInfo = userContextUtil.getCurrentUserInfo();
        if (currentUserInfo == null) {
            log.error("[GET-ACTIVE-PERIOD] Cannot get current user info");
            throw new NotFoundException("Không thể lấy thông tin người dùng hiện tại");
        }
        
        String currentStudentId = currentUserInfo.getId();
        String studentMajorId = currentUserInfo.getMajorId();
        String studentCohortId = currentUserInfo.getCohortId();
        String studentMasterTrack = currentUserInfo.getMasterTrack();
        
        log.info("[GET-ACTIVE-PERIOD] Student: id={}, majorId={}, cohortId={}, masterTrack={}", 
                currentStudentId, studentMajorId, studentCohortId, studentMasterTrack);
        
        if (studentMajorId == null || studentMajorId.isBlank() || studentCohortId == null || studentCohortId.isBlank()) {
            log.error("[GET-ACTIVE-PERIOD] Student missing majorId or cohortId");
            return null;
        }
        
        Instant currentTime = Instant.now();
        CommitteeRegistrationPeriod activePeriod = findActivePeriod(type, studentMajorId, studentCohortId, studentMasterTrack, currentTime);
        
        if (activePeriod == null) {
            log.info("[GET-ACTIVE-PERIOD] No active period found");
            return null;
        }
        
        log.info("[GET-ACTIVE-PERIOD] Found period: id={}, name={}", activePeriod.getId(), activePeriod.getName());
        
        CommitteeApproval studentExistingApproval = findStudentApproval(currentStudentId, activePeriod.getId());
        
        ActiveCommitteePeriodResponse response = buildActivePeriodResponse(activePeriod, studentExistingApproval);
        
        log.info("[GET-ACTIVE-PERIOD] Response: periodId={}, approvalStatus={}", 
                activePeriod.getId(), studentExistingApproval != null ? studentExistingApproval.getStatus() : "null");
        
        return response;
    }

    private CommitteeRegistrationPeriod findActivePeriod(CommitteeType type, String majorId, String cohortId, String masterTrack, Instant currentTime) {
        CommitteeRegistrationPeriod period = null;
        
        if (masterTrack != null && !masterTrack.isBlank()) {
            try {
                MasterTrack masterTrackEnum = MasterTrack.valueOf(masterTrack);
                period = committeeRegistrationPeriodRepository
                        .findFirstByTypeAndMasterTrackAndMajorIdAndCohortIdAndEnabledTrueAndEndDateAfterOrderByStartDateDescCreatedAtDesc(
                                type, masterTrackEnum, majorId, cohortId, currentTime)
                        .orElse(null);
                        
                if (period != null) {
                    log.info("[GET-ACTIVE-PERIOD] Found period with matching masterTrack: periodId={}, track={}", 
                            period.getId(), masterTrackEnum);
                    return period;
                }
                
                log.info("[GET-ACTIVE-PERIOD] No period found with masterTrack={}, trying general period (track=null)", masterTrackEnum);
            } catch (IllegalArgumentException invalidMasterTrack) {
                log.warn("[GET-ACTIVE-PERIOD] Invalid masterTrack value: {}", masterTrack);
            }
        }
        
        period = committeeRegistrationPeriodRepository
                .findFirstByTypeAndMajorIdAndCohortIdAndMasterTrackIsNullAndEnabledTrueAndEndDateAfter(
                        type, majorId, cohortId, currentTime)
                .orElse(null);
        
        if (period != null) {
            log.info("[GET-ACTIVE-PERIOD] Found general period (track=null): periodId={}", period.getId());
        } else {
            log.info("[GET-ACTIVE-PERIOD] No active period found for type={}, majorId={}, cohortId={}", 
                    type, majorId, cohortId);
        }
        
        return period;
    }

    private CommitteeApproval findStudentApproval(String studentId, String periodId) {
        return committeeApprovalRepository
                .findByStudentIdAndPeriodId(studentId, periodId)
                .orElse(null);
    }

    private ActiveCommitteePeriodResponse buildActivePeriodResponse(
            CommitteeRegistrationPeriod period,
            CommitteeApproval existingApproval) {
        
        return ActiveCommitteePeriodResponse.builder()
                .periodId(period.getId())
                .periodName(period.getName())
                .startDate(period.getStartDate())
                .endDate(period.getEndDate())
                .description(period.getDescription())
                .approvalStatus(existingApproval != null ? existingApproval.getStatus() : null)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CommitteeApprovalDetailResponse> getCommitteeApprovalsById(
            String periodId,
            int page,
            int pageSize,
            String search) {
        log.info("[GET-COMMITTEE-APPROVALS] Getting committee approvals for periodId={}, page={}, pageSize={}, search={}", 
                periodId, page, pageSize, search);
        
        if (!committeeRegistrationPeriodRepository.existsById(periodId)) {
            throw new ResourceNotFoundException("CommitteeRegistrationPeriod", "id", periodId);
        }

        List<CommitteeApproval> approvals = committeeApprovalRepository.findByPeriodId(periodId);
        log.info("[GET-COMMITTEE-APPROVALS] Found {} approvals for period id={}", approvals.size(), periodId);

        if (approvals.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        List<String> studentIds = approvals.stream()
                .map(CommitteeApproval::getStudentId)
                .distinct()
                .collect(Collectors.toList());

        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentIds);

        List<CommitteeApprovalDetailResponse> committeeApprovals = approvals.stream()
                .map(approval -> buildCommitteeApprovalDetail(approval, registrations))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (search != null && !search.trim().isEmpty()) {
            String searchQuery = search.trim().toLowerCase();
            committeeApprovals = committeeApprovals.stream()
                    .filter(detail ->
                            (detail.getFullName() != null && detail.getFullName().toLowerCase().contains(searchQuery)) ||
                            (detail.getPersonCode() != null && detail.getPersonCode().toLowerCase().contains(searchQuery))
                    )
                    .collect(Collectors.toList());
        }

        log.info("[GET-COMMITTEE-APPROVALS] Retrieved {} committee approvals for period id={}", 
                committeeApprovals.size(), periodId);
        
        return paginationService.paginate(committeeApprovals, page, pageSize);
    }

    private CommitteeApprovalDetailResponse buildCommitteeApprovalDetail(
            CommitteeApproval approval,
            List<StudentRegistration> registrations) {
        
        StudentInfoResponse studentInfo = transformationService.getStudentInfoById(approval.getStudentId());
        if (studentInfo == null) {
            log.warn("[BUILD-COMMITTEE-APPROVAL-DETAIL] Student info not found for studentId={}", approval.getStudentId());
            return null;
        }

        StudentRegistration registration = registrations.stream()
                .filter(r -> r.getStudentId().equals(approval.getStudentId()))
                .findFirst()
                .orElse(null);

        String topicTitle = null;
        String topicTitleEn = null;
        String thesisWorkDirection = null;
        List<CommitteeApprovalDetailResponse.InstructorBasicInfo> instructors = new ArrayList<>();

        if (registration != null) {
            thesisWorkDirection = registration.getThesisWorkDirection();
            StudentRegistrationDetailResponse registrationDetail = 
                    transformationService.buildStudentRegistrationDetailResponse(registration);
            if (registrationDetail != null) {
                topicTitle = registrationDetail.getTopicTitle();
                topicTitleEn = registrationDetail.getTopicTitleEn();
                
                if (registration.getInstructorAssignmentIds() != null) {
                    instructors = registration.getInstructorAssignmentIds().stream()
                            .map(assignmentId -> {
                                try {
                                    return instructorAssignmentRepository.findById(assignmentId).orElse(null);
                                } catch (Exception e) {
                                    return null;
                                }
                            })
                            .filter(Objects::nonNull)
                            .filter(assignment -> assignment.getStatus() != AssignmentStatus.REPLACED && assignment.getStatus() != AssignmentStatus.REJECTED)
                            .map(assignment -> {
                                InstructorInfoResponse instructorInfo = transformationService.getInstructorInfoById(assignment.getInstructorId());
                                if (instructorInfo == null) return null;
                                
                                return CommitteeApprovalDetailResponse.InstructorBasicInfo.builder()
                                        .instructorName(instructorInfo.getFullName())
                                        .degrees(instructorInfo.getDegrees())
                                        .mode(assignment.getMode() != null ? assignment.getMode().toString() : null)
                                        .organization(instructorInfo.getOrganization())
                                        .build();
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                }
            }
        }

        return CommitteeApprovalDetailResponse.builder()
                .id(approval.getId())
                .studentId(approval.getStudentId())
                .personCode(studentInfo.getPersonCode())
                .fullName(studentInfo.getFullName())
                .dateOfBirth(studentInfo.getDateOfBirth())
                .classGroup(studentInfo.getClassGroup())
                .gender(studentInfo.getGender())
                .email(studentInfo.getEmail())
                .topicTitle(topicTitle)
                .topicTitleEn(topicTitleEn)
                .thesisWorkDirection(thesisWorkDirection)
                .instructors(instructors)
                .approvalId(approval.getId())
                .periodId(approval.getPeriodId())
                .approvalType(approval.getApprovalType())
                .approvalStatus(approval.getStatus())
                .submitData(approval.getSubmitData())
                .approvalHistory(approval.getHistory())
                .build();
    }

    @Override
    public PaginationResponse<StudentAssignTopicInstructorResponse> getStudentAssignTopicInstructorById(
            String id, int page, int pageSize, String search) {
        log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] Getting assign topic instructor for committee period id={}, page={}, pageSize={}, search={}",
                id, page, pageSize, search);
        
        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeRegistrationPeriod", "id", id));
        
        List<String> studentIds = period.getStudentIds();
        if (studentIds == null || studentIds.isEmpty()) {
            log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] No student IDs found in committee period id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] Found {} student IDs in committee period id={}", studentIds.size(), id);
        
        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(studentIds);
        
        if (registrations.isEmpty()) {
            log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] No registrations found for committee period id={}", id);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }
        
        List<StudentRegistration> passedRegistrations = registrations.stream()
                .filter(reg -> reg.getDecisionId() != null && !reg.getDecisionId().isEmpty())
                .collect(Collectors.toList());
        
        log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] Found {} passed students (with decisionId) out of {} total registrations",
                passedRegistrations.size(), registrations.size());
        
        List<StudentAssignTopicInstructorResponse> studentAssignResponses = passedRegistrations.stream()
                .map(transformationService::buildStudentAssignTopicInstructorResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.trim().toLowerCase();
            studentAssignResponses = studentAssignResponses.stream()
                    .filter(s -> {
                        boolean matchStudent = (s.getStudent() != null && s.getStudent().getFullName() != null 
                                && s.getStudent().getFullName().toLowerCase().contains(searchLower))
                                || (s.getStudent() != null && s.getStudent().getPersonCode() != null 
                                && s.getStudent().getPersonCode().toLowerCase().contains(searchLower));
                        
                        boolean matchTopic = s.getTopic() != null 
                                && ((s.getTopic().getTitle() != null && s.getTopic().getTitle().toLowerCase().contains(searchLower))
                                || (s.getTopic().getTitleEn() != null && s.getTopic().getTitleEn().toLowerCase().contains(searchLower)));
                        
                        return matchStudent || matchTopic;
                    })
                    .collect(Collectors.toList());
        }
        
        log.info("[GET-ASSIGN-TOPIC-INSTRUCTOR] Retrieved {} assign responses for committee period id={}", 
                studentAssignResponses.size(), id);
        
        return paginationService.paginate(studentAssignResponses, page, pageSize);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<StudentRegistrationDetailResponse> getEligibleStudentsByPeriodId(
            String periodId,
            int page,
            int pageSize,
            String search) {
        log.info("[GET-ELIGIBLE-STUDENTS] Getting eligible students for periodId={}, page={}, pageSize={}, search={}", 
                periodId, page, pageSize, search);

        if (periodId == null || periodId.trim().isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        if (!committeeRegistrationPeriodRepository.existsById(periodId)) {
            throw new ResourceNotFoundException("CommitteeRegistrationPeriod", "id", periodId);
        }

        // Use the same logic as getStudentIdsById() to ensure consistency with statistics
        List<String> approvedStudentIds = getApprovedStudentIds(periodId);

        if (approvedStudentIds.isEmpty()) {
            log.info("[GET-ELIGIBLE-STUDENTS] No approved students found for periodId={}", periodId);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        log.info("[GET-ELIGIBLE-STUDENTS] Found {} approved student IDs for periodId={}", approvedStudentIds.size(), periodId);

        // Get all registrations for these students (similar to getStudentIdsById logic)
        // This ensures we get the same count as statistics which uses getStudentIdsById()
        List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentIdIn(approvedStudentIds);

        if (registrations.isEmpty()) {
            log.info("[GET-ELIGIBLE-STUDENTS] No registrations found for approved student IDs in periodId={}", periodId);
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        // Map to response, ensuring one registration per student (take first if multiple exist)
        // This matches the statistics logic which counts unique student IDs
        Map<String, StudentRegistration> studentRegistrationMap = new HashMap<>();
        for (StudentRegistration registration : registrations) {
            String studentId = registration.getStudentId();
            // Keep first registration found for each student to ensure one-to-one mapping
            if (!studentRegistrationMap.containsKey(studentId)) {
                studentRegistrationMap.put(studentId, registration);
            }
        }

        List<StudentRegistrationDetailResponse> mapped = studentRegistrationMap.values().stream()
                .map(transformationService::buildStudentRegistrationDetailResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (search != null && !search.trim().isEmpty()) {
            String q = search.trim().toLowerCase();
            mapped = mapped.stream()
                    .filter(s ->
                            (s.getFullName() != null && s.getFullName().toLowerCase().contains(q)) ||
                            (s.getPersonCode() != null && s.getPersonCode().toLowerCase().contains(q)) ||
                            (s.getTopicTitle() != null && s.getTopicTitle().toLowerCase().contains(q)) ||
                            (s.getTopicTitleEn() != null && s.getTopicTitleEn().toLowerCase().contains(q))
                    )
                    .collect(Collectors.toList());
        }

        log.info("[GET-ELIGIBLE-STUDENTS] Found {} eligible students for periodId={}", mapped.size(), periodId);
        return paginationService.paginate(mapped, page, pageSize);
    }

    private List<String> getApprovedStudentIds(String periodId) {
        CommitteeRegistrationPeriod period = committeeRegistrationPeriodRepository.findById(periodId)
                .orElse(null);
        
        if (period == null || period.getType() == null) {
            return Collections.emptyList();
        }
        
        List<CommitteeApproval> approvals = committeeApprovalRepository
                .findByPeriodIdAndStatusAndApprovalType(periodId, AssignmentStatus.APPROVED, period.getType());
        
        if (approvals.isEmpty()) {
            return Collections.emptyList();
        }

        return approvals.stream()
                .map(CommitteeApproval::getStudentId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }
}
