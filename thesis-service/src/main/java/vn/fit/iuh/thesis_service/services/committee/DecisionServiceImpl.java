package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeMember;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeSession;
import vn.fit.iuh.thesis_service.domain.committee.Decision;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeRegistrationPeriod;
import vn.fit.iuh.thesis_service.dtos.request.committee.DecisionRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.DecisionResponse;
import vn.fit.iuh.thesis_service.mappers.committee.DecisionMapper;
import vn.fit.iuh.thesis_service.repositories.committee.DecisionRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeMemberRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeSessionRepository;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.registration.InstructorAssignmentService;
import vn.fit.iuh.thesis_service.services.registration.StudentRegistrationService;

import java.util.List;
import java.util.Optional;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DecisionServiceImpl.java
 * @date 8/1/2025 7:30 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DecisionServiceImpl implements DecisionService {
    private final DecisionRepository decisionRepository;
    private final DecisionMapper decisionMapper;
    private final PaginationService paginationService;
    private final CommitteeRepository committeeRepository;
    private final CommitteeMemberRepository committeeMemberRepository;
    private final CommitteeSessionRepository committeeSessionRepository;
    private final CommitteeRegistrationPeriodRepository committeeRegistrationPeriodRepository;
    private final StudentRegistrationService studentRegistrationService;
    private final InstructorAssignmentService instructorAssignmentService;

    @Override
    @Transactional
    public DecisionResponse create(DecisionRequest request) {
        log.info("Creating new decision with decision number: {}", request.getDecisionNumber());
        Decision entity = decisionMapper.toEntity(request);
        Decision saved = decisionRepository.save(entity);
        
        if (DecisionType.ESTABLISHMENT.equals(request.getDecisionType())) {
            log.info("ESTABLISHMENT decision created, updating committee status from DRAFT to ACTIVE for period: {}", request.getPeriodId());
            try {
                List<Committee> draftCommittees = committeeRepository.findByPeriodIdAndStatus(request.getPeriodId(), CommitteeStatus.DRAFT);
                
                for (Committee committee : draftCommittees) {
                    committee.setStatus(CommitteeStatus.ACTIVE);
                    committeeRepository.save(committee);
                    log.info("Updated committee {} status from DRAFT to ACTIVE", committee.getId());
                    
                    List<CommitteeMember> committeeMembers = committeeMemberRepository.findByCommitteeId(committee.getId());
                    for (CommitteeMember member : committeeMembers) {
                        if (MemberStatus.DRAFT.equals(member.getStatus())) {
                            member.setStatus(MemberStatus.ACTIVE);
                            committeeMemberRepository.save(member);
                            log.info("Updated committee member {} status from DRAFT to ACTIVE", member.getId());
                        }
                    }
                    
                    List<CommitteeSession> committeeSessions = committeeSessionRepository.findByCommitteeId(committee.getId());
                    for (CommitteeSession session : committeeSessions) {
                        if (SessionStatus.DRAFT.equals(session.getStatus())) {
                            session.setStatus(SessionStatus.ACTIVE);
                            committeeSessionRepository.save(session);
                            log.info("Updated committee session {} status from DRAFT to ACTIVE", session.getId());
                        }
                    }
                }
                
                log.info("Successfully updated {} committees and related members/sessions to ACTIVE", draftCommittees.size());
            } catch (Exception e) {
                log.error("Error updating committee status: {}", e.getMessage());
            }
        }
        
        // Handle PROPOSAL_APPROVAL committee type with APPROVAL decision
        if (DecisionType.APPROVAL.equals(request.getDecisionType())) {
            handleProposalApprovalDecision(request);
        }
        
        // Handle DEFENSE committee type with RESULT decision
        if (DecisionType.RESULT.equals(request.getDecisionType())) {
            handleDefenseResultDecision(request);
        }
        
        return decisionMapper.toResponse(saved);
    }
    
    /**
     * Handle APPROVAL decision for PROPOSAL_APPROVAL committee type
     * Updates student registrations and instructor assignments to OFFICIAL status
     */
    private void handleProposalApprovalDecision(DecisionRequest request) {
        log.info("[PROPOSAL-APPROVAL] Processing APPROVAL decision for period: {}", request.getPeriodId());
        
        try {
            Optional<CommitteeRegistrationPeriod> periodOpt = committeeRegistrationPeriodRepository.findById(request.getPeriodId());
            
            if (periodOpt.isEmpty()) {
                log.warn("[PROPOSAL-APPROVAL] Period not found: {}", request.getPeriodId());
                return;
            }
            
            CommitteeRegistrationPeriod period = periodOpt.get();
            
            // Only process if this is a PROPOSAL_APPROVAL committee
            if (period.getType() != CommitteeType.PROPOSAL_APPROVAL) {
                log.debug("[PROPOSAL-APPROVAL] Period type is {}, skipping PROPOSAL_APPROVAL logic", period.getType());
                return;
            }
            
            List<String> studentIds = period.getStudentIds();
            if (studentIds == null || studentIds.isEmpty()) {
                log.warn("[PROPOSAL-APPROVAL] No students in period: {}", request.getPeriodId());
                return;
            }
            
            log.info("[PROPOSAL-APPROVAL] Marking {} students as OFFICIAL with assignedDate: {}", 
                    studentIds.size(), request.getDecisionDate());
            
            // Update student registrations
            studentRegistrationService.markStudentsAsOfficial(studentIds, request.getDecisionDate());
            
            // Update instructor assignments
            instructorAssignmentService.markAssignmentsAsOfficial(studentIds, request.getIssuedBy());
            
            log.info("[PROPOSAL-APPROVAL] Successfully processed APPROVAL decision for {} students", studentIds.size());
            
        } catch (Exception e) {
            log.error("[PROPOSAL-APPROVAL] Error processing APPROVAL decision: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Handle RESULT decision for DEFENSE committee type
     * Updates student registrations to ENDED status and decrements instructor counts
     */
    private void handleDefenseResultDecision(DecisionRequest request) {
        log.info("[DEFENSE-RESULT] Processing RESULT decision for period: {}", request.getPeriodId());
        
        try {
            Optional<CommitteeRegistrationPeriod> periodOpt = committeeRegistrationPeriodRepository.findById(request.getPeriodId());
            
            if (periodOpt.isEmpty()) {
                log.warn("[DEFENSE-RESULT] Period not found: {}", request.getPeriodId());
                return;
            }
            
            CommitteeRegistrationPeriod period = periodOpt.get();
            
            // Only process if this is a DEFENSE committee
            if (period.getType() != CommitteeType.DEFENSE) {
                log.debug("[DEFENSE-RESULT] Period type is {}, skipping DEFENSE logic", period.getType());
                return;
            }
            
            List<String> studentIds = period.getStudentIds();
            if (studentIds == null || studentIds.isEmpty()) {
                log.warn("[DEFENSE-RESULT] No students in period: {}", request.getPeriodId());
                return;
            }
            
            log.info("[DEFENSE-RESULT] Marking {} students as ENDED with endedDate: {}", 
                    studentIds.size(), request.getDecisionDate());
            
            // Update student registrations
            studentRegistrationService.markStudentsAsEnded(studentIds, request.getDecisionDate());
            
            // End instructor assignments and decrement counts
            instructorAssignmentService.endAssignmentsAndDecrementCounts(studentIds, request.getIssuedBy());
            
            log.info("[DEFENSE-RESULT] Successfully processed RESULT decision for {} students", studentIds.size());
            
        } catch (Exception e) {
            log.error("[DEFENSE-RESULT] Error processing RESULT decision: {}", e.getMessage(), e);
        }
    }

    @Override
    public DecisionResponse update(String id, DecisionRequest request) {
        log.info("Updating decision with id: {}", id);
        Decision entity = decisionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Decision not found with id: " + id));
        
        decisionMapper.updateEntity(entity, request);
        Decision updated = decisionRepository.save(entity);
        return decisionMapper.toResponse(updated);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting decision with id: {}", id);
        if (!decisionRepository.existsById(id)) {
            throw new RuntimeException("Decision not found with id: " + id);
        }
        decisionRepository.deleteById(id);
    }

    @Override
    public DecisionResponse findById(String id) {
        log.info("Finding decision with id: {}", id);
        return decisionRepository.findById(id)
                .map(decisionMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Decision not found with id: " + id));
    }

    @Override
    public PaginationResponse<DecisionResponse> findAll(int page, int pageSize) {
        log.info("Finding all decisions with page: {}, size: {}", page, pageSize);
        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<DecisionResponse> decisionPage = decisionRepository.findAll(pageable)
                .map(decisionMapper::toResponse);
        return paginationService.paginate(decisionPage);
    }

    @Override
    public List<DecisionResponse> findByPeriodId(String periodId) {
        log.info("Finding decisions by period id: {}", periodId);
        List<Decision> decisions = decisionRepository.findByPeriodId(periodId);
        return decisionMapper.toResponseList(decisions);
    }
}
