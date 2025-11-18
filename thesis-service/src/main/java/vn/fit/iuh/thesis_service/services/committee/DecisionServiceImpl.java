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
import vn.fit.iuh.thesis_service.domain.committee.RoleAssignment;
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
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeApprovalRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;
import vn.fit.iuh.thesis_service.services.registration.InstructorAssignmentService;
import vn.fit.iuh.thesis_service.services.registration.StudentRegistrationService;
import vn.fit.iuh.thesis_service.services.academic.TopicService;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.dtos.request.academic.TopicApprovalRequest;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
    private final CommitteeApprovalRepository committeeApprovalRepository;
    private final StudentRegistrationService studentRegistrationService;
    private final InstructorAssignmentService instructorAssignmentService;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final TopicService topicService;

    @Override
    @Transactional
    public DecisionResponse create(DecisionRequest request) {
        log.info("Creating new decision with decision number: {}, decisionType: {}", request.getDecisionNumber(), request.getDecisionType());
        log.info("Request passedStudentIds: {}", request.getPassedStudentIds());
        Decision entity = decisionMapper.toEntity(request);
        Decision saved = decisionRepository.save(entity);
        
        if (DecisionType.ESTABLISHMENT.equals(request.getDecisionType())) {
            log.info("ESTABLISHMENT decision created, updating committee status from DRAFT to ACTIVE for period: {}", request.getPeriodId());
            try {
                List<Committee> draftCommittees = committeeRepository.findByPeriodIdAndStatus(request.getPeriodId(), CommitteeStatus.DRAFT);
                
                for (Committee committee : draftCommittees) {
                    committee.setStatus(CommitteeStatus.ACTIVE);
                    committeeRepository.save(committee);
                    log.info("Updated committee {} status from DRAFT to ACTIVE with decisionDate {}", 
                            committee.getId(), request.getDecisionDate());
                    
                    List<CommitteeSession> committeeSessions = committeeSessionRepository.findByCommitteeId(committee.getId());
                    
                    Set<String> assignedMemberIds = new HashSet<>();
                    for (CommitteeSession session : committeeSessions) {
                        if (session.getRoleAssignments() != null) {
                            for (RoleAssignment roleAssignment : session.getRoleAssignments()) {
                                if (roleAssignment != null && roleAssignment.getCommitteeMemberId() != null) {
                                    assignedMemberIds.add(roleAssignment.getCommitteeMemberId());
                                }
                            }
                        }
                    }
                    
                    log.info("Found {} assigned members in committee {} sessions", assignedMemberIds.size(), committee.getId());
                    
                    if (!assignedMemberIds.isEmpty()) {
                        List<CommitteeMember> committeeMembers = committeeMemberRepository.findByCommitteeId(committee.getId());
                        for (CommitteeMember member : committeeMembers) {
                            if (assignedMemberIds.contains(member.getId()) && MemberStatus.DRAFT.equals(member.getStatus())) {
                                member.setStatus(MemberStatus.ACTIVE);
                                committeeMemberRepository.save(member);
                                log.info("Updated assigned committee member {} status from DRAFT to ACTIVE", member.getId());
                            }
                        }
                    } else {
                        log.warn("No assigned members found in committee {} sessions. Skipping member status update.", committee.getId());
                    }
                    
                    for (CommitteeSession session : committeeSessions) {
                        if (SessionStatus.DRAFT.equals(session.getStatus())) {
                            session.setStatus(SessionStatus.ACTIVE);
                            committeeSessionRepository.save(session);
                            log.info("Updated committee session {} status from DRAFT to ACTIVE", session.getId());
                        }
                    }
                }
                
                log.info("Successfully updated {} committees and related members/sessions to ACTIVE", draftCommittees.size());
                
                handleDefenseLogicForEstablishment(request);
                
            } catch (Exception e) {
                log.error("Error updating committee status: {}", e.getMessage());
            }
        }
        
        // Handle PROPOSAL_APPROVAL logic for RESULT decisions
        if (DecisionType.RESULT.equals(request.getDecisionType())) {
            log.info("RESULT decision created, processing PROPOSAL_APPROVAL logic for period: {}", request.getPeriodId());
            try {
                handleProposalApprovalLogicForResult(saved.getId(), request);
            } catch (Exception e) {
                log.error("Error processing RESULT decision logic: {}", e.getMessage());
            }

            markCommitteesAndSessionsAsCompleted(request.getPeriodId());
        }
        
        if (DecisionType.ASSIGNMENT.equals(request.getDecisionType())) {
            log.info("ASSIGNMENT decision created, processing PROPOSAL_APPROVAL logic for period: {}", request.getPeriodId());
            try {
                handleAssignmentLogicForProposalApproval(saved.getId(), request);
            } catch (Exception e) {
                log.error("Error processing ASSIGNMENT decision logic: {}", e.getMessage());
            }

            markCommitteesAndSessionsAsCompleted(request.getPeriodId());
        }
        
        return decisionMapper.toResponse(saved);
    }
    
    private void handleDefenseLogicForEstablishment(DecisionRequest request) {
        log.info("[DEFENSE-ESTABLISHMENT] Checking period type for period: {}", request.getPeriodId());
        
        try {
            Optional<CommitteeRegistrationPeriod> periodOpt = committeeRegistrationPeriodRepository.findById(request.getPeriodId());
            
            if (periodOpt.isEmpty()) {
                log.warn("[DEFENSE-ESTABLISHMENT] Period not found: {}", request.getPeriodId());
                return;
            }
            
            CommitteeRegistrationPeriod period = periodOpt.get();
            CommitteeType periodType = period.getType();
            
            log.info("[DEFENSE-ESTABLISHMENT] Period type: {}", periodType);
            
            if (periodType == CommitteeType.DEFENSE) {
                handleDefenseLogic(request, period);
            } else {
                log.debug("[DEFENSE-ESTABLISHMENT] Period type {} does not require additional processing", periodType);
            }
            
        } catch (Exception e) {
            log.error("[DEFENSE-ESTABLISHMENT] Error processing DEFENSE establishment logic: {}", e.getMessage(), e);
        }
    }
    
    private void handleProposalApprovalLogicForResult(String decisionId, DecisionRequest request) {
        log.info("[PROPOSAL-APPROVAL-RESULT] Checking period type for period: {}", request.getPeriodId());
        
        try {
            Optional<CommitteeRegistrationPeriod> periodOpt = committeeRegistrationPeriodRepository.findById(request.getPeriodId());
            
            if (periodOpt.isEmpty()) {
                log.warn("[PROPOSAL-APPROVAL-RESULT] Period not found: {}", request.getPeriodId());
                return;
            }
            
            CommitteeRegistrationPeriod period = periodOpt.get();
            CommitteeType periodType = period.getType();
            
            log.info("[PROPOSAL-APPROVAL-RESULT] Period type: {}", periodType);
            
            if (periodType == CommitteeType.PROPOSAL_APPROVAL) {
                handleProposalApprovalLogic(decisionId, request, period);
            } else {
                log.debug("[PROPOSAL-APPROVAL-RESULT] Period type {} does not require additional processing", periodType);
            }
            
        } catch (Exception e) {
            log.error("[PROPOSAL-APPROVAL-RESULT] Error processing PROPOSAL_APPROVAL result logic: {}", e.getMessage(), e);
        }
    }
    
    private void handleProposalApprovalLogic(String decisionId, DecisionRequest request, CommitteeRegistrationPeriod period) {
        log.info("[PROPOSAL-APPROVAL] Processing decision for PROPOSAL_APPROVAL committee");
        
        try {
            // Get the list of passed students from the request
            List<String> passedStudentIds = request.getPassedStudentIds();
            
            if (passedStudentIds == null || passedStudentIds.isEmpty()) {
                log.warn("[PROPOSAL-APPROVAL] No passed students provided in request for period: {}", request.getPeriodId());
                return;
            }
            
            log.info("[PROPOSAL-APPROVAL] Processing {} passed students with decisionId: {}", 
                    passedStudentIds.size(), decisionId);
            
            // Mark students as OFFICIAL and assign decision ID
            for (String studentId : passedStudentIds) {
                try {
                    List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
                    
                    if (registrations.isEmpty()) {
                        log.warn("[PROPOSAL-APPROVAL] No registration found for studentId: {}", studentId);
                        continue;
                    }
                    
                    StudentRegistration registration = registrations.get(0);
                    registration.setDecisionId(decisionId);
                    registration.setAssignedDate(request.getDecisionDate());
                    studentRegistrationRepository.save(registration);
                    
                    log.debug("[PROPOSAL-APPROVAL] Assigned decisionId {} to student {}", decisionId, studentId);
                    
                } catch (Exception e) {
                    log.error("[PROPOSAL-APPROVAL] Error updating studentId {}: {}", studentId, e.getMessage());
                }
            }
            
            // Mark students as OFFICIAL
            studentRegistrationService.markStudentsAsOfficial(passedStudentIds, request.getDecisionDate());
            
            // Mark instructor assignments as OFFICIAL
            instructorAssignmentService.markAssignmentsAsOfficial(passedStudentIds, request.getIssuedBy());
            
            log.info("[PROPOSAL-APPROVAL] Successfully processed {} passed students", passedStudentIds.size());
            
        } catch (Exception e) {
            log.error("[PROPOSAL-APPROVAL] Error processing PROPOSAL_APPROVAL logic: {}", e.getMessage(), e);
        }
    }
    
    private void handleAssignmentLogicForProposalApproval(String decisionId, DecisionRequest request) {
        log.info("[ASSIGNMENT] Processing ASSIGNMENT decision for period: {}", request.getPeriodId());
        
        try {
            Optional<CommitteeRegistrationPeriod> periodOpt = committeeRegistrationPeriodRepository.findById(request.getPeriodId());
            
            if (periodOpt.isEmpty()) {
                log.warn("[ASSIGNMENT] Period not found: {}", request.getPeriodId());
                return;
            }
            
            CommitteeRegistrationPeriod period = periodOpt.get();
            CommitteeType periodType = period.getType();
            
            log.info("[ASSIGNMENT] Period type: {}", periodType);
            
            if (periodType != CommitteeType.PROPOSAL_APPROVAL) {
                log.debug("[ASSIGNMENT] Period type {} is not PROPOSAL_APPROVAL, skipping assignment logic", periodType);
                return;
            }
            
            List<String> passedStudentIds = request.getPassedStudentIds();
            log.info("[ASSIGNMENT] Received passedStudentIds from request: {}", passedStudentIds);
            
            if (passedStudentIds == null || passedStudentIds.isEmpty()) {
                log.warn("[ASSIGNMENT] No passed students provided in request for period: {}", request.getPeriodId());
                return;
            }
            
            // Filter to only include students with APPROVED CommitteeApproval
            List<String> approvedStudentIds = getApprovedStudentIds(request.getPeriodId(), periodType);
            List<String> filteredStudentIds = passedStudentIds.stream()
                    .filter(approvedStudentIds::contains)
                    .collect(java.util.stream.Collectors.toList());
            
            if (filteredStudentIds.isEmpty()) {
                log.warn("[ASSIGNMENT] No approved students found after filtering for period: {}", request.getPeriodId());
                return;
            }
            
            log.info("[ASSIGNMENT] Processing {} approved students (filtered from {} passed students) with decisionId: {}", 
                    filteredStudentIds.size(), passedStudentIds.size(), decisionId);
            
            for (String studentId : filteredStudentIds) {
                try {
                    List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
                    
                    if (registrations.isEmpty()) {
                        log.warn("[ASSIGNMENT] No registration found for studentId: {}", studentId);
                        continue;
                    }
                    
                    StudentRegistration registration = registrations.get(0);
                    registration.setDecisionId(decisionId);
                    registration.setAssignedDate(request.getDecisionDate());
                    studentRegistrationRepository.save(registration);
                    
                    log.debug("[ASSIGNMENT] Assigned decisionId {} to student {}", decisionId, studentId);
                    
                } catch (Exception e) {
                    log.error("[ASSIGNMENT] Error updating studentId {}: {}", studentId, e.getMessage());
                }
            }
            
            studentRegistrationService.markStudentsAsOfficial(filteredStudentIds, request.getDecisionDate());
            
            // Mark instructor assignments as OFFICIAL
            instructorAssignmentService.markAssignmentsAsOfficial(filteredStudentIds, request.getIssuedBy());
            
            // Mark topics as APPROVED
            markTopicsAsApproved(filteredStudentIds, request.getIssuedBy());
            
            log.info("[ASSIGNMENT] Successfully assigned decisionId and marked {} approved students as OFFICIAL", filteredStudentIds.size());
            
        } catch (Exception e) {
            log.error("[ASSIGNMENT] Error processing ASSIGNMENT logic: {}", e.getMessage(), e);
        }
    }
    
    private void markTopicsAsApproved(List<String> studentIds, String actorId) {
        log.info("[ASSIGNMENT-TOPICS] Marking topics as APPROVED for {} students, actorId={}", 
                studentIds.size(), actorId);
        
        if (studentIds == null || studentIds.isEmpty()) {
            log.warn("[ASSIGNMENT-TOPICS] No students provided");
            return;
        }
        
        int updatedCount = 0;
        Set<String> processedTopicIds = new HashSet<>();
        
        for (String studentId : studentIds) {
            try {
                List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
                
                if (registrations.isEmpty()) {
                    log.debug("[ASSIGNMENT-TOPICS] No registration found for studentId={}", studentId);
                    continue;
                }
                
                StudentRegistration registration = registrations.get(0);
                String topicId = registration.getTopicId();
                
                if (topicId == null || topicId.isBlank()) {
                    log.debug("[ASSIGNMENT-TOPICS] No topicId found for studentId={}", studentId);
                    continue;
                }
                
                // Skip if topic already processed (multiple students can have same topic)
                if (processedTopicIds.contains(topicId)) {
                    log.debug("[ASSIGNMENT-TOPICS] Topic {} already processed, skipping", topicId);
                    continue;
                }
                
                try {
                    TopicApprovalRequest topicRequest = new TopicApprovalRequest();
                    topicRequest.setStatus(AssignmentStatus.APPROVED);
                    topicRequest.setNote("Đề tài được phê duyệt sau quyết định phân công");
                    topicRequest.setActorId(actorId);
                    
                    topicService.updateTopicStatus(topicId, topicRequest);
                    processedTopicIds.add(topicId);
                    updatedCount++;
                    
                    log.debug("[ASSIGNMENT-TOPICS] Updated topic to APPROVED, topicId={}, studentId={}", 
                            topicId, studentId);
                    
                } catch (Exception e) {
                    log.error("[ASSIGNMENT-TOPICS] Error updating topicId={} for studentId={}: {}", 
                            topicId, studentId, e.getMessage());
                }
                
            } catch (Exception e) {
                log.error("[ASSIGNMENT-TOPICS] Error processing studentId={}: {}", studentId, e.getMessage());
            }
        }
        
        log.info("[ASSIGNMENT-TOPICS] Successfully updated {} topics", updatedCount);
    }

    private void markCommitteesAndSessionsAsCompleted(String periodId) {
        log.info("[COMMITTEE-COMPLETION] Marking committees and sessions as COMPLETED for period: {}", periodId);

        try {
            List<Committee> committees = committeeRepository.findByPeriodId(periodId);

            if (committees == null || committees.isEmpty()) {
                log.info("[COMMITTEE-COMPLETION] No committees found for period: {}", periodId);
                return;
            }

            int committeeUpdates = 0;
            int sessionUpdates = 0;

            for (Committee committee : committees) {
                boolean committeeUpdated = false;

                if (committee.getStatus() == null || !CommitteeStatus.COMPLETED.equals(committee.getStatus())) {
                    committee.setStatus(CommitteeStatus.COMPLETED);
                    committeeRepository.save(committee);
                    committeeUpdated = true;
                    committeeUpdates++;
                }

                List<CommitteeSession> sessions = committeeSessionRepository.findByCommitteeId(committee.getId());
                if (sessions != null && !sessions.isEmpty()) {
                    for (CommitteeSession session : sessions) {
                        if (session.getStatus() != SessionStatus.COMPLETED) {
                            session.setStatus(SessionStatus.COMPLETED);
                            committeeSessionRepository.save(session);
                            sessionUpdates++;
                        }
                    }
                }

                if (committeeUpdated) {
                    log.debug("[COMMITTEE-COMPLETION] Committee {} marked as COMPLETED", committee.getId());
                }
            }

            log.info("[COMMITTEE-COMPLETION] Completed status update for period {}. Committees updated: {}, sessions updated: {}",
                    periodId, committeeUpdates, sessionUpdates);
        } catch (Exception e) {
            log.error("[COMMITTEE-COMPLETION] Error while marking committees/sessions as COMPLETED for period {}: {}",
                    periodId, e.getMessage(), e);
        }
    }

    private void handleDefenseLogic(DecisionRequest request, CommitteeRegistrationPeriod period) {
        log.info("[DEFENSE] Processing ESTABLISHMENT decision for DEFENSE committee");
        
        try {
            List<String> studentIds = period.getStudentIds();
            if (studentIds == null || studentIds.isEmpty()) {
                log.warn("[DEFENSE] No students in period: {}", request.getPeriodId());
                return;
            }
            
            // Filter to only include students with APPROVED CommitteeApproval
            List<String> approvedStudentIds = getApprovedStudentIds(request.getPeriodId(), period.getType());
            List<String> filteredStudentIds = studentIds.stream()
                    .filter(approvedStudentIds::contains)
                    .collect(java.util.stream.Collectors.toList());
            
            if (filteredStudentIds.isEmpty()) {
                log.warn("[DEFENSE] No approved students found after filtering for period: {}", request.getPeriodId());
                return;
            }
            
            log.info("[DEFENSE] Marking {} approved students (filtered from {} total students) as ENDED with endedDate: {}", 
                    filteredStudentIds.size(), studentIds.size(), request.getDecisionDate());
            
            studentRegistrationService.markStudentsAsEnded(filteredStudentIds, request.getDecisionDate());
            
            instructorAssignmentService.endAssignmentsAndDecrementCounts(filteredStudentIds, request.getIssuedBy());
            
            // Mark topics as ENDED
            markTopicsAsEnded(filteredStudentIds, request.getIssuedBy());
            
            log.info("[DEFENSE] Successfully processed {} approved students", filteredStudentIds.size());
            
        } catch (Exception e) {
            log.error("[DEFENSE] Error processing DEFENSE logic: {}", e.getMessage(), e);
        }
    }
    
    private List<String> getApprovedStudentIds(String periodId, CommitteeType periodType) {
        if (periodId == null || periodType == null) {
            log.warn("[GET-APPROVED-STUDENTS] PeriodId or periodType is null");
            return List.of();
        }
        
        List<vn.fit.iuh.thesis_service.domain.registration.CommitteeApproval> approvals = committeeApprovalRepository
                .findByPeriodIdAndStatusAndApprovalType(periodId, AssignmentStatus.APPROVED, periodType);
        
        List<String> approvedStudentIds = approvals.stream()
                .map(vn.fit.iuh.thesis_service.domain.registration.CommitteeApproval::getStudentId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
        
        log.info("[GET-APPROVED-STUDENTS] Found {} approved students for periodId={}, periodType={}", 
                approvedStudentIds.size(), periodId, periodType);
        
        return approvedStudentIds;
    }
    
    private void markTopicsAsEnded(List<String> studentIds, String actorId) {
        log.info("[DEFENSE-TOPICS] Marking topics as ENDED for {} students, actorId={}", 
                studentIds.size(), actorId);
        
        if (studentIds == null || studentIds.isEmpty()) {
            log.warn("[DEFENSE-TOPICS] No students provided");
            return;
        }
        
        int updatedCount = 0;
        Set<String> processedTopicIds = new HashSet<>();
        
        for (String studentId : studentIds) {
            try {
                List<StudentRegistration> registrations = studentRegistrationRepository.findByStudentId(studentId);
                
                if (registrations.isEmpty()) {
                    log.debug("[DEFENSE-TOPICS] No registration found for studentId={}", studentId);
                    continue;
                }
                
                StudentRegistration registration = registrations.get(0);
                String topicId = registration.getTopicId();
                
                if (topicId == null || topicId.isBlank()) {
                    log.debug("[DEFENSE-TOPICS] No topicId found for studentId={}", studentId);
                    continue;
                }
                
                // Skip if topic already processed (multiple students can have same topic)
                if (processedTopicIds.contains(topicId)) {
                    log.debug("[DEFENSE-TOPICS] Topic {} already processed, skipping", topicId);
                    continue;
                }
                
                try {
                    TopicApprovalRequest topicRequest = new TopicApprovalRequest();
                    topicRequest.setStatus(AssignmentStatus.ENDED);
                    topicRequest.setNote("Đề tài kết thúc sau quyết định thành lập hội đồng bảo vệ");
                    topicRequest.setActorId(actorId);
                    
                    topicService.updateTopicStatus(topicId, topicRequest);
                    processedTopicIds.add(topicId);
                    updatedCount++;
                    
                    log.debug("[DEFENSE-TOPICS] Updated topic to ENDED, topicId={}, studentId={}", 
                            topicId, studentId);
                    
                } catch (Exception e) {
                    log.error("[DEFENSE-TOPICS] Error updating topicId={} for studentId={}: {}", 
                            topicId, studentId, e.getMessage());
                }
                
            } catch (Exception e) {
                log.error("[DEFENSE-TOPICS] Error processing studentId={}: {}", studentId, e.getMessage());
            }
        }
        
        log.info("[DEFENSE-TOPICS] Successfully updated {} topics", updatedCount);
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
