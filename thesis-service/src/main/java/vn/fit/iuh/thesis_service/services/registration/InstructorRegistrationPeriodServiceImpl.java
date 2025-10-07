package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import vn.fit.iuh.thesis_service.domain.registration.InstructorRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRegistrationPeriodUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveInstructorsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorAppendStudentsToPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.request.registration.InstructorRemoveStudentsFromPeriodRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.*;
import vn.fit.iuh.thesis_service.dtos.response.registration.InstructorAssignmentPeriodResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;
import vn.fit.iuh.thesis_service.exceptions.ConflictException;
import vn.fit.iuh.thesis_service.exceptions.NotFoundException;
import vn.fit.iuh.thesis_service.exceptions.RegistrationPeriodClosedException;
import vn.fit.iuh.thesis_service.mappers.registration.InstructorRegistrationPeriodMapper;
import vn.fit.iuh.thesis_service.repositories.registration.InstructorRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.services.UserTransformationService;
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
    private final InstructorRegistrationPeriodMapper instructorRegistrationPeriodMapper;
    
    private final UserTransformationService transformationService;
    private final PaginationService paginationService;

    @Override
    public InstructorRegistrationPeriodCreateResponse createInstructorRegistrationPeriodForMaster(InstructorRegistrationPeriodCreateRequest request) {
        log.info("[CREATE-PERIOD] Creating period: {}", request.getName());
        Instant startDate = request.getStartDate();
        List<InstructorRegistrationPeriod> existingPeriods = instructorRegistrationPeriodRepository
                .findByMajorIdAndCohortId(request.getMajorId(), request.getCohortId());
        for (InstructorRegistrationPeriod existingPeriod : existingPeriods) {
            if (existingPeriod.getEndDate() != null && startDate.isBefore(existingPeriod.getEndDate())) {
                throw new ConflictException("Ngày bắt đầu không thể trước ngày kết thúc của đợt đăng ký hiện tại: " + existingPeriod.getName());
            }
        }
        InstructorRegistrationPeriod newInstructorPeriod = instructorRegistrationPeriodMapper.toEntity(request);
        InstructorRegistrationPeriod createdInstructorPeriod = instructorRegistrationPeriodRepository.save(newInstructorPeriod);
        log.info("[CREATE-PERIOD] Created successfully: {}", createdInstructorPeriod.getId());
        return instructorRegistrationPeriodMapper.toResponseCreate(createdInstructorPeriod);
    }

    @Override
    public InstructorRegistrationPeriodUpdateResponse updatePeriod(String id, InstructorRegistrationPeriodUpdateRequest request) {
        log.info("[UPDATE-PERIOD] Updating period: {}", id);

        InstructorRegistrationPeriod instructorPeriodToUpdate = instructorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + id));
        if (!instructorPeriodToUpdate.getEnabled()) {
            log.warn("[UPDATE-PERIOD] Period already disabled: {}", id);
            throw new RegistrationPeriodClosedException("Không thể cập nhật khi đợt đăng ký đã bị vô hiệu hóa.");
        }
        instructorRegistrationPeriodMapper.updateEntity(instructorPeriodToUpdate, request);
        if (instructorPeriodToUpdate.getStartDate() != null && instructorPeriodToUpdate.getEndDate() != null) {
            if (instructorPeriodToUpdate.getStartDate().isAfter(instructorPeriodToUpdate.getEndDate())) {
                throw new IllegalArgumentException("Ngày bắt đầu không thể sau ngày kết thúc");
            }
        }

        InstructorRegistrationPeriod updatedInstructorPeriod = instructorRegistrationPeriodRepository.save(instructorPeriodToUpdate);
        log.info("[UPDATE-PERIOD] Updated successfully: {}", id);
        return instructorRegistrationPeriodMapper.toResponseUpdate(updatedInstructorPeriod);
    }

    @Override
    public PaginationResponse<InstructorRegistrationPeriodResponse> findByMajorAndCohort(int page, int pageSize, String sortBy, String sortDir, String majorId, String cohortId) {
        log.info("[FIND-BY-MAJOR-AND-COHORT] majorId={}, cohortId={}, page={}", majorId, cohortId, page);

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(direction, sortBy));

        Page<InstructorRegistrationPeriod> instructorPeriodsPage = instructorRegistrationPeriodRepository.findByMajorIdAndCohortId(majorId, cohortId, pageable);

        Page<InstructorRegistrationPeriodResponse> responsePage = instructorPeriodsPage.map(instructorRegistrationPeriodMapper::toResponse);
        PaginationResponse<InstructorRegistrationPeriodResponse> paginatedInstructorPeriods = paginationService.paginate(responsePage);

        log.info("[FIND-BY-MAJOR-AND-COHORT] Found {} periods", paginatedInstructorPeriods.getTotalElements());
        return paginatedInstructorPeriods;
    }

    @Override
    public List<InstructorRegistrationPeriodSelectOptionsResponse> findSelectOptionsByMajorAndCohort(String majorId, String cohortId) {
        log.info("[FIND-SELECT-OPTIONS] majorId={}, cohortId={}", majorId, cohortId);

        List<InstructorRegistrationPeriod> instructorPeriods = instructorRegistrationPeriodRepository
                .findByMajorIdAndCohortId(majorId, cohortId);

        instructorPeriods.sort(Comparator.comparing(InstructorRegistrationPeriod::getCreatedAt,
                Comparator.nullsLast(Comparator.naturalOrder())).reversed());

        return instructorPeriods.stream()
                .map(instructorPeriod -> new InstructorRegistrationPeriodSelectOptionsResponse(instructorPeriod.getId(), instructorPeriod.getName()))
                .toList();
    }

    @Override
    public List<String> getStudentsByPeriodId(String periodId) {
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đợt đăng ký giảng viên với ID: " + periodId));
        List<String> studentIds = instructorPeriod.getStudentIds();
        return studentIds != null ? studentIds : Collections.emptyList();
    }

    @Override
    public PaginationResponse<StudentInfoResponse> getStudentDetailsByPeriodId(String periodId, int page, int pageSize) {
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đợt đăng ký giảng viên với ID: " + periodId));
        List<String> studentIds = instructorPeriod.getStudentIds();
        if (studentIds == null || studentIds.isEmpty()) {
            return paginationService.paginate(Collections.emptyList(), page, pageSize);
        }

        List<StudentInfoResponse> studentInfoResponses = new ArrayList<>();
        for (String studentId : studentIds) {
            StudentInfoResponse studentInfo = transformationService.getStudentInfoById(studentId);
            if (studentInfo != null) studentInfoResponses.add(studentInfo);
        }

        return paginationService.paginate(studentInfoResponses, page, pageSize);
    }

    @Override
    public void appendStudentsToPeriod(InstructorAppendStudentsToPeriodRequest request) {
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));

        List<String> studentIdsToAdd = request.getStudentIds();
        if (studentIdsToAdd != null && !studentIdsToAdd.isEmpty()) {
            if (instructorPeriod.getStudentIds() == null) {
                instructorPeriod.setStudentIds(new ArrayList<>());
            }
            Set<String> currentStudentIds = new HashSet<>(instructorPeriod.getStudentIds());
            currentStudentIds.addAll(studentIdsToAdd);
            instructorPeriod.setStudentIds(new ArrayList<>(currentStudentIds));
            instructorRegistrationPeriodRepository.save(instructorPeriod);
        }
    }

    @Override
    public void removeStudentsFromPeriod(InstructorRemoveStudentsFromPeriodRequest request) {
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));

        List<String> studentIdsToRemove = request.getStudentIds();
        if (studentIdsToRemove != null && !studentIdsToRemove.isEmpty() && instructorPeriod.getStudentIds() != null) {
            instructorPeriod.getStudentIds().removeAll(studentIdsToRemove);
            instructorRegistrationPeriodRepository.save(instructorPeriod);
        }
    }

    @Override
    public InstructorAssignmentPeriodResponse findById(String id, int page, int size) {
        log.info("[FIND-BY-ID] periodId={}, page={}", id, page);
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đăng ký người hướng dẫn với ID: " + id));
        return buildInstructorAssignmentResponse(instructorPeriod, page, size, "[FIND-BY-ID]");
    }

    @Override
    public InstructorAssignmentPeriodResponse getLatestActivePeriodByFaculty(int page, int size) {
        log.info("[GET-LATEST-ACTIVE] page={}", page);
        InstructorRegistrationPeriod latestActivePeriod = instructorRegistrationPeriodRepository
                .findTopByEnabledTrueAndEndDateAfterOrderByStartDateDescCreatedAtDesc(Instant.now());
        
        if (latestActivePeriod == null) {
            log.info("[GET-LATEST-ACTIVE] No active period found");
            return null;
        }
        
        return buildInstructorAssignmentResponse(latestActivePeriod, page, size, "[GET-LATEST-ACTIVE]");
    }

    private InstructorAssignmentPeriodResponse buildInstructorAssignmentResponse(InstructorRegistrationPeriod instructorPeriod, int page, int size, String logPrefix) {
        List<String> instructorIds = instructorPeriod.getInstructorIds();
        List<InstructorInfoResponse> instructorInfoResponses = new ArrayList<>();
        
        if (instructorIds != null && !instructorIds.isEmpty()) {
            instructorInfoResponses = instructorIds.stream()
                    .map(transformationService::getInstructorInfoById)
                    .filter(Objects::nonNull)
                    .toList();
        }
        
        PaginationResponse<InstructorInfoResponse> instructorPagination = paginationService.paginate(instructorInfoResponses, page, size);
        
        InstructorAssignmentPeriodResponse instructorAssignmentResponse = instructorRegistrationPeriodMapper.toAssignmentPeriodResponse(instructorPeriod);
        instructorAssignmentResponse.setInstructors(instructorPagination);
        
        log.info("{} Found {} instructors", logPrefix, instructorPagination.getTotalElements());
        return instructorAssignmentResponse;
    }


    
    @Override
    public void appendInstructorsToPeriod(InstructorAppendInstructorsToPeriodRequest request) {
        log.info("[APPEND-INSTRUCTORS] periodId={}, count={}", request.getId(), request.getInstructorIds().size());

        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));

        List<String> instructorIdsToAdd = request.getInstructorIds();

        if (instructorPeriod.getInstructorIds() == null) {
            instructorPeriod.setInstructorIds(new ArrayList<>());
        }
        instructorPeriod.getInstructorIds().addAll(instructorIdsToAdd);
        instructorRegistrationPeriodRepository.save(instructorPeriod);
        log.info("[APPEND-INSTRUCTORS] Success: periodId={}, total={}", request.getId(), instructorPeriod.getInstructorIds().size());
    }

    @Override
    public void removeInstructorsFromPeriod(InstructorRemoveInstructorsToPeriodRequest request) {
        log.info("[REMOVE-INSTRUCTORS] periodId={}, count={}", request.getId(), request.getInstructorIds() == null ? 0 : request.getInstructorIds().size());
        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy kỳ đợt đăng ký nào: " + request.getId()));

        List<String> instructorIdsToRemove = request.getInstructorIds();
        if (instructorIdsToRemove != null && !instructorIdsToRemove.isEmpty()) {
            if (instructorPeriod.getInstructorIds() != null) {
                instructorPeriod.getInstructorIds().removeAll(instructorIdsToRemove);
                log.info("[REMOVE-INSTRUCTORS] Removed {} instructors", instructorIdsToRemove.size());
            }
        }

        instructorRegistrationPeriodRepository.save(instructorPeriod);
    }

    @Override
    public PaginationResponse<InstructorInfoResponse> getSupervisorsWithStudentCountsByPeriod(String periodId, int page, int pageSize) {
        log.info("[GET-SUPERVISORS] periodId={}, page={}", periodId, page);

        InstructorRegistrationPeriod instructorPeriod = instructorRegistrationPeriodRepository.findById(periodId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đợt đăng ký giảng viên với id: " + periodId));

        List<String> instructorIds = instructorPeriod.getInstructorIds();
        List<InstructorInfoResponse> instructorInfoResponses = new ArrayList<>();
        
        if (instructorIds != null && !instructorIds.isEmpty()) {
            instructorInfoResponses = instructorIds.stream()
                    .map(transformationService::getInstructorInfoById)
                    .filter(Objects::nonNull)
                    .toList();
        }

        PaginationResponse<InstructorInfoResponse> paginatedInstructors = paginationService.paginate(instructorInfoResponses, page, pageSize);
        log.info("[GET-SUPERVISORS] Found {} instructors", paginatedInstructors.getTotalElements());

        return paginatedInstructors;
    }
}