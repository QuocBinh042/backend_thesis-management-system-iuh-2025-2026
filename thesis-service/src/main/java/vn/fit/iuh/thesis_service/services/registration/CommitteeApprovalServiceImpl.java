package vn.fit.iuh.thesis_service.services.registration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.ActionType;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.domain.registration.ApprovalHistory;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeApproval;
import vn.fit.iuh.thesis_service.dtos.request.registration.CommitteeApprovalCreateRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.registration.CommitteeApprovalResponse;
import vn.fit.iuh.thesis_service.exceptions.DuplicateResourceException;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.registration.CommitteeApprovalMapper;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeApprovalRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeApprovalServiceImpl.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeApprovalServiceImpl implements CommitteeApprovalService {
    
    private final CommitteeApprovalRepository committeeApprovalRepository;
    private final CommitteeApprovalMapper committeeApprovalMapper;
    private final PaginationService paginationService;
    private final CommitteeRegistrationPeriodService committeeRegistrationPeriodService;

    @Override
    @Transactional
    public CommitteeApprovalResponse create(CommitteeApprovalCreateRequest request) {
        log.info("[CREATE] Creating committee approval for studentId={}, periodId={}", 
                request.getStudentId(), request.getPeriodId());

        Optional<CommitteeApproval> existingApprovalOpt = committeeApprovalRepository
                .findByStudentIdAndPeriodId(request.getStudentId(), request.getPeriodId());
        
        if (existingApprovalOpt.isPresent()) {
            CommitteeApproval existingApproval = existingApprovalOpt.get();
            
            if (existingApproval.getStatus() == AssignmentStatus.REJECTED) {
                log.info("[CREATE] Found rejected approval, allowing re-registration, approvalId={}, studentId={}, periodId={}", 
                        existingApproval.getId(), request.getStudentId(), request.getPeriodId());
                
                existingApproval.setSubmitData(request.getSubmitData());
                existingApproval.setStatus(AssignmentStatus.PENDING);
                
                List<ApprovalHistory> historyList = existingApproval.getHistory();
                if (historyList == null) {
                    historyList = new ArrayList<>();
                }
                ApprovalHistory reRegisterRecord = ApprovalHistory.builder()
                        .action(ActionType.CREATED)
                        .actorId(request.getStudentId())
                        .previousStatus(AssignmentStatus.REJECTED)
                        .newStatus(AssignmentStatus.PENDING)
                        .note("Đăng ký lại sau khi bị từ chối")
                        .createdAt(Instant.now())
                        .build();
                historyList.add(reRegisterRecord);
                existingApproval.setHistory(historyList);
                
                CommitteeApproval savedApproval = committeeApprovalRepository.save(existingApproval);
                
                try {
                    committeeRegistrationPeriodService.addStudentToPeriod(
                            request.getPeriodId(), 
                            request.getStudentId());
                    log.info("[CREATE] Successfully added studentId={} to periodId={} (re-registration)", 
                            request.getStudentId(), request.getPeriodId());
                } catch (Exception e) {
                    log.warn("[CREATE] Failed to add studentId={} to periodId={} (re-registration), error={}. Approval was still updated.", 
                            request.getStudentId(), request.getPeriodId(), e.getMessage());
                }
                
                CommitteeApprovalResponse response = committeeApprovalMapper.toResponse(savedApproval);
                
                log.info("[CREATE] Successfully re-registered committee approval with id={}", response.getId());
                return response;
            } else {
                throw new DuplicateResourceException(
                        "Committee approval already exists for this student and period with status: " + existingApproval.getStatus());
            }
        }

        CommitteeApproval approval = committeeApprovalMapper.toEntity(request);
        
        if (approval.getStatus() == null) {
            approval.setStatus(AssignmentStatus.PENDING);
        }
        
        List<ApprovalHistory> historyList = new ArrayList<>();
        ApprovalHistory creationRecord = ApprovalHistory.builder()
                .action(ActionType.CREATED)
                .actorId(request.getStudentId())
                .newStatus(approval.getStatus())
                .note("Tạo yêu cầu xét duyệt")
                .createdAt(Instant.now())
                .build();
        historyList.add(creationRecord);
        approval.setHistory(historyList);

        CommitteeApproval savedApproval = committeeApprovalRepository.save(approval);
        
        try {
            committeeRegistrationPeriodService.addStudentToPeriod(
                    request.getPeriodId(), 
                    request.getStudentId());
            log.info("[CREATE] Successfully added studentId={} to periodId={}", 
                    request.getStudentId(), request.getPeriodId());
        } catch (Exception e) {
            log.warn("[CREATE] Failed to add studentId={} to periodId={}, error={}. Approval was still created.", 
                    request.getStudentId(), request.getPeriodId(), e.getMessage());
        }
        
        CommitteeApprovalResponse response = committeeApprovalMapper.toResponse(savedApproval);

        log.info("[CREATE] Successfully created committee approval with id={}", response.getId());
        return response;
    }

    @Override
    @Transactional
    public CommitteeApprovalResponse update(String id, CommitteeApprovalCreateRequest request) {
        log.info("[UPDATE] Updating committee approval id={}", id);

        CommitteeApproval existingApproval = committeeApprovalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeApproval", "id", id));

        AssignmentStatus previousStatus = existingApproval.getStatus();
        
        existingApproval.setPeriodId(request.getPeriodId());
        existingApproval.setStudentId(request.getStudentId());
        existingApproval.setApprovalType(request.getApprovalType());
        existingApproval.setSubmitData(request.getSubmitData());
        
        if (request.getStatus() != null) {
            existingApproval.setStatus(request.getStatus());
        }

        if (previousStatus != existingApproval.getStatus()) {
            List<ApprovalHistory> historyList = existingApproval.getHistory();
            if (historyList == null) {
                historyList = new ArrayList<>();
            }
            
            ApprovalHistory updateRecord = ApprovalHistory.builder()
                    .action(ActionType.UPDATED)
                    .actorId(request.getStudentId())
                    .previousStatus(previousStatus)
                    .newStatus(existingApproval.getStatus())
                    .note("Cập nhật trạng thái xét duyệt")
                    .createdAt(Instant.now())
                    .build();
            historyList.add(updateRecord);
            existingApproval.setHistory(historyList);
        }

        CommitteeApproval updatedApproval = committeeApprovalRepository.save(existingApproval);
        CommitteeApprovalResponse response = committeeApprovalMapper.toResponse(updatedApproval);

        log.info("[UPDATE] Successfully updated committee approval id={}", id);
        return response;
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE] Deleting committee approval id={}", id);

        if (!committeeApprovalRepository.existsById(id)) {
            throw new ResourceNotFoundException("CommitteeApproval", "id", id);
        }

        committeeApprovalRepository.deleteById(id);
        log.info("[DELETE] Successfully deleted committee approval id={}", id);
    }

    @Override
    public CommitteeApprovalResponse findById(String id) {
        log.info("[FIND_BY_ID] Finding committee approval id={}", id);

        CommitteeApproval approval = committeeApprovalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeApproval", "id", id));

        return committeeApprovalMapper.toResponse(approval);
    }

    @Override
    public PaginationResponse<CommitteeApprovalResponse> findAll(int page, int pageSize) {
        log.info("[FIND_ALL] Finding all committee approvals, page={}, pageSize={}", page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CommitteeApproval> approvalPage = committeeApprovalRepository.findAll(pageable);

        Page<CommitteeApprovalResponse> responsePage = approvalPage.map(committeeApprovalMapper::toResponse);

        return paginationService.paginate(responsePage);
    }

    @Override
    public List<CommitteeApprovalResponse> findByStudentId(String studentId) {
        log.info("[FIND_BY_STUDENT] Finding committee approvals for studentId={}", studentId);

        List<CommitteeApproval> approvals = committeeApprovalRepository.findByStudentId(studentId);
        return approvals.stream()
                .map(committeeApprovalMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CommitteeApprovalResponse> findByPeriodId(String periodId) {
        log.info("[FIND_BY_PERIOD] Finding committee approvals for periodId={}", periodId);

        List<CommitteeApproval> approvals = committeeApprovalRepository.findByPeriodId(periodId);
        return approvals.stream()
                .map(committeeApprovalMapper::toResponse)
                .collect(Collectors.toList());
    }
}

