package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeSession;
import vn.fit.iuh.thesis_service.domain.committee.RoleAssignment;
import vn.fit.iuh.thesis_service.constants.enums.MemberStatus;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateSessionResultRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeSessionResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.BulkUpdateSessionResultResponse;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.committee.CommitteeSessionMapper;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeSessionRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeMemberRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.ArrayList;
import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeSessionServiceImpl.java
 * @date 8/12/2025 9:55 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommitteeSessionServiceImpl implements CommitteeSessionService {

    private final CommitteeSessionRepository committeeSessionRepository;
    private final CommitteeMemberRepository committeeMemberRepository;
    private final CommitteeSessionMapper committeeSessionMapper;
    private final PaginationService paginationService;

    @Override
    @Transactional
    public CommitteeSessionResponse create(CommitteeSessionCreateRequest request) {
        log.info("[CREATE-SESSION] Creating committee session, studentId={}", request.getStudentId());

        CommitteeSession newSession = committeeSessionMapper.toEntity(request);
        CommitteeSession savedSession = committeeSessionRepository.save(newSession);

        for (RoleAssignment assignment : request.getRoleAssignments()) {
            committeeMemberRepository.updateStatusByUserId(assignment.getCommitteeMemberId(), MemberStatus.ACTIVE);
            log.info("[CREATE-SESSION] Updated member status to ACTIVE, userId={}", 
                    assignment.getCommitteeMemberId());
        }

        log.info("[CREATE-SESSION] Successfully created committee session, sessionId={}, status={}",
                savedSession.getId(), savedSession.getStatus());

        return committeeSessionMapper.toResponse(savedSession);
    }

    @Override
    @Transactional
    public CommitteeSessionResponse update(String sessionId, CommitteeSessionUpdateRequest request) {
        log.info("[UPDATE-SESSION] Updating committee session, sessionId={}", sessionId);

        CommitteeSession existingSession = committeeSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeSession", "id", sessionId));

        committeeSessionMapper.updateEntity(existingSession, request);

        CommitteeSession updatedSession = committeeSessionRepository.save(existingSession);

        log.info("[UPDATE-SESSION] Successfully updated committee session, sessionId={}", sessionId);
        return committeeSessionMapper.toResponse(updatedSession);
    }

    @Override
    @Transactional
    public void delete(String sessionId) {
        log.info("[DELETE-SESSION] Deleting committee session, sessionId={}", sessionId);

        if (!committeeSessionRepository.existsById(sessionId)) {
            throw new ResourceNotFoundException("CommitteeSession", "id", sessionId);
        }

        committeeSessionRepository.deleteById(sessionId);
        log.info("[DELETE-SESSION] Successfully deleted committee session, sessionId={}", sessionId);
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeSessionResponse findById(String sessionId) {
        log.info("[FIND-SESSION-BY-ID] Finding committee session, sessionId={}", sessionId);

        CommitteeSession session = committeeSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeSession", "id", sessionId));

        return committeeSessionMapper.toResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CommitteeSessionResponse> findAll(int page, int pageSize) {
        log.info("[FIND-ALL-SESSIONS] Finding all committee sessions, page={}, pageSize={}", page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CommitteeSession> sessions = committeeSessionRepository.findAll(pageable);

        return paginationService.paginate(
                sessions.map(committeeSessionMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommitteeSessionResponse> findByStudentId(String studentId) {
        log.info("[FIND-BY-STUDENT] Finding sessions by student, studentId={}", studentId);

        List<CommitteeSession> sessions = committeeSessionRepository.findByStudentId(studentId);

        return sessions.stream()
                .map(committeeSessionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CommitteeSessionResponse> findByStudentId(String studentId, int page, int pageSize) {
        log.info("[FIND-BY-STUDENT-PAGINATED] Finding sessions by student, studentId={}, page={}, pageSize={}",
                studentId, page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CommitteeSession> sessions = committeeSessionRepository.findByStudentId(studentId, pageable);

        return paginationService.paginate(
                sessions.map(committeeSessionMapper::toResponse)
        );
    }

    @Override
    @Transactional
    public CommitteeSessionResponse updateRoleAssignments(String committeeId, String studentId, List<RoleAssignment> roleAssignments) {
        log.info("[UPDATE-ROLE-ASSIGNMENTS] Updating role assignments for student, studentId={}", studentId);

        List<CommitteeSession> sessions = committeeSessionRepository.findByStudentId(studentId);
        if (sessions.isEmpty()) {
            throw new ResourceNotFoundException("CommitteeSession", "studentId", studentId);
        }

        CommitteeSession session = sessions.get(sessions.size() - 1);

        session.setRoleAssignments(roleAssignments);

        CommitteeSession updatedSession = committeeSessionRepository.save(session);

        for (RoleAssignment assignment : roleAssignments) {
            committeeMemberRepository.updateStatusAndCommitteeIdByUserId(
                    assignment.getCommitteeMemberId(), MemberStatus.ACTIVE, committeeId);
            log.info("[UPDATE-ROLE-ASSIGNMENTS] Updated member status to ACTIVE, userId={}, committeeId={}", 
                    assignment.getCommitteeMemberId(), committeeId);
        }

        log.info("[UPDATE-ROLE-ASSIGNMENTS] Successfully updated role assignments for student, studentId={}, sessionId={}", 
                studentId, updatedSession.getId());

        return committeeSessionMapper.toResponse(updatedSession);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCommitteeAndStudent(String committeeId, String studentId) {
        log.info("[EXISTS-BY-COMMITTEE-AND-STUDENT] Checking if session exists, committeeId={}, studentId={}", 
                committeeId, studentId);

        boolean exists = committeeSessionRepository.existsByCommitteeIdAndStudentId(committeeId, studentId);
        
        log.info("[EXISTS-BY-COMMITTEE-AND-STUDENT] Session exists: {} for committeeId={}, studentId={}", 
                exists, committeeId, studentId);
        
        return exists;
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeSessionResponse findByCommitteeAndStudent(String committeeId, String studentId) {
        log.info("[FIND-BY-COMMITTEE-AND-STUDENT] Finding session, committeeId={}, studentId={}", 
                committeeId, studentId);

        CommitteeSession session = committeeSessionRepository.findByCommitteeIdAndStudentId(committeeId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeSession", 
                        "committeeId and studentId", committeeId + " and " + studentId));

        log.info("[FIND-BY-COMMITTEE-AND-STUDENT] Found session, sessionId={}", session.getId());
        return committeeSessionMapper.toResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommitteeSessionResponse> findByCommitteeId(String committeeId) {
        log.info("[FIND-BY-COMMITTEE] Finding sessions by committee, committeeId={}", committeeId);

        List<CommitteeSession> sessions = committeeSessionRepository.findByCommitteeId(committeeId);

        return sessions.stream()
                .map(committeeSessionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public BulkUpdateSessionResultResponse bulkUpdateSessionResult(BulkUpdateSessionResultRequest request) {
        log.info("[BULK-UPDATE-SESSION-RESULT] Bulk updating session results for {} students in committee {}", 
                request.getStudentResults().size(), request.getCommitteeId());

        List<BulkUpdateSessionResultResponse.UpdateResult> results = new ArrayList<>();
        int totalUpdated = 0;
        int totalFailed = 0;

        for (BulkUpdateSessionResultRequest.StudentResult studentResult : request.getStudentResults()) {
            try {
                CommitteeSession session = committeeSessionRepository.findByCommitteeIdAndStudentId(
                        request.getCommitteeId(), studentResult.getStudentId())
                        .orElseThrow(() -> new ResourceNotFoundException("CommitteeSession", 
                                "committeeId and studentId", 
                                request.getCommitteeId() + " and " + studentResult.getStudentId()));

                session.setFinalResult(studentResult.getFinalResult());
                
                if (studentResult.getScoringNotes() != null && !studentResult.getScoringNotes().trim().isEmpty()) {
                    session.setScoringNotes(studentResult.getScoringNotes().trim());
                }
                
                if (studentResult.getProtocolFileId() != null && !studentResult.getProtocolFileId().trim().isEmpty()) {
                    session.setProtocolFileId(studentResult.getProtocolFileId().trim());
                }
                CommitteeSession updatedSession = committeeSessionRepository.save(session);

                CommitteeSessionResponse sessionResponse = committeeSessionMapper.toResponse(updatedSession);

                results.add(new BulkUpdateSessionResultResponse.UpdateResult(
                        studentResult.getStudentId(),
                        true,
                        "Successfully updated",
                        sessionResponse
                ));
                totalUpdated++;

            } catch (Exception e) {
                log.error("[BULK-UPDATE-SESSION-RESULT] Failed to update student {} in committee {}: {}", 
                        studentResult.getStudentId(), request.getCommitteeId(), e.getMessage());
                results.add(new BulkUpdateSessionResultResponse.UpdateResult(
                        studentResult.getStudentId(),
                        false,
                        e.getMessage(),
                        null
                ));
                totalFailed++;
            }
        }

        log.info("[BULK-UPDATE-SESSION-RESULT] Completed bulk update: {} successful, {} failed", totalUpdated, totalFailed);

        return new BulkUpdateSessionResultResponse(totalUpdated, totalFailed, results);
    }

    @Override
    @Transactional
    public BulkUpdateSessionResultResponse bulkUpdateMemberScores(
        String committeeId, 
        java.util.List<vn.fit.iuh.thesis_service.dtos.request.committee.BulkUpdateMemberScoresRequest.StudentMemberScores> studentScores
    ) {
        log.info("[BULK-UPDATE-MEMBER-SCORES] Starting bulk update for committee {} with {} student scores", 
            committeeId, studentScores.size());
        java.util.List<BulkUpdateSessionResultResponse.UpdateResult> results = new java.util.ArrayList<>();
        int totalUpdated = 0;
        int totalFailed = 0;
        for (var studentScore : studentScores) {
            try {
                CommitteeSession session = committeeSessionRepository.findByCommitteeIdAndStudentId(committeeId, studentScore.getStudentId())
                    .orElseThrow(() -> new vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException(
                        "CommitteeSession", "committeeId and studentId", committeeId + " and " + studentScore.getStudentId()
                    ));
                for (var memScore : studentScore.getMemberScores()) {
                    boolean updated = false;
                    for (RoleAssignment assignment : session.getRoleAssignments()) {
                        if (assignment != null && memScore.getCommitteeMemberId().equals(assignment.getCommitteeMemberId())) {
                            assignment.setFinalScore(memScore.getFinalScore());
                            updated = true;
                            break;
                        }
                    }
                    if (!updated) {
                        throw new vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException(
                            "RoleAssignment", "committeeMemberId", memScore.getCommitteeMemberId());
                    }
                }
                
                List<Double> scores = session.getRoleAssignments().stream()
                    .filter(ra -> ra.getFinalScore() != null)
                    .map(RoleAssignment::getFinalScore)
                    .toList();

                if (!scores.isEmpty()) {
                    double avg = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                    session.setFinalScore(avg);
                    
                    session.setFinalResult(avg >= 6.0 
                        ? SessionResult.PASS 
                        : SessionResult.FAIL);
                    
                    log.info("[BULK-UPDATE-MEMBER-SCORES] Calculated finalScore={}, finalResult={} for studentId={}", 
                        avg, session.getFinalResult(), studentScore.getStudentId());
                }
                
                if (studentScore.getScoringNotes() != null) {
                    session.setScoringNotes(studentScore.getScoringNotes());
                }
                if (studentScore.getProtocolFileId() != null) {
                    session.setProtocolFileId(studentScore.getProtocolFileId());
                }
                
                CommitteeSession updatedSession = committeeSessionRepository.save(session);
                CommitteeSessionResponse sessionResponse = committeeSessionMapper.toResponse(updatedSession);
                results.add(new BulkUpdateSessionResultResponse.UpdateResult(
                    studentScore.getStudentId(), true, "Successfully updated member scores", sessionResponse
                ));
                totalUpdated++;
            } catch (Exception e) {
                log.error("[BULK-UPDATE-MEMBER-SCORES] Failed to update scores for student {} in committee {}: {}", 
                    studentScore.getStudentId(), committeeId, e.getMessage(), e);
                results.add(new BulkUpdateSessionResultResponse.UpdateResult(
                    studentScore.getStudentId(), false, e.getMessage(), null
                ));
                totalFailed++;
            }
        }
        log.info("[BULK-UPDATE-MEMBER-SCORES] Completed bulk update for committee {}: {} successful, {} failed", 
            committeeId, totalUpdated, totalFailed);
        return new BulkUpdateSessionResultResponse(totalUpdated, totalFailed, results);
    }
}
