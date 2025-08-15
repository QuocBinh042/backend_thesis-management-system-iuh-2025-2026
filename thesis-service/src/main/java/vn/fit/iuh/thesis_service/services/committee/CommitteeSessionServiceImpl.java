package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeSession;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionCreateRequest;
import vn.fit.iuh.thesis_service.dtos.request.committee.CommitteeSessionUpdateRequest;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeSessionResponse;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.committee.CommitteeSessionMapper;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeSessionRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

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
    private final CommitteeSessionMapper committeeSessionMapper;
    private final PaginationService paginationService;

    @Override
    @Transactional
    public CommitteeSessionResponse create(CommitteeSessionCreateRequest request) {
        log.info("[CREATE-SESSION] Creating committee session, committeeId={}, sessionNumber={}",
                request.getCommitteeId(), request.getSessionNumber());

        CommitteeSession session = committeeSessionMapper.toEntity(request);
        CommitteeSession saved = committeeSessionRepository.save(session);

        log.info("[CREATE-SESSION] Successfully created committee session, sessionId={}, status={}",
                saved.getId(), saved.getStatus());

        return committeeSessionMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CommitteeSessionResponse update(String id, CommitteeSessionUpdateRequest request) {
        log.info("[UPDATE-SESSION] Updating committee session, sessionId={}", id);

        CommitteeSession existingSession = committeeSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeSession", "id", id));

        if (request.getSessionNumber() != null) {
            existingSession.setSessionNumber(request.getSessionNumber());
        }
        if (request.getScheduleInfo() != null) {
            existingSession.setScheduleInfo(request.getScheduleInfo());
        }
        if (request.getDurationMinutes() != null) {
            existingSession.setDurationMinutes(request.getDurationMinutes());
        }
        if (request.getAttendees() != null) {
            existingSession.setAttendees(request.getAttendees());
        }
        if (request.getStudentResults() != null) {
            existingSession.setStudentResults(request.getStudentResults());
        }
        if (request.getScoringData() != null) {
            existingSession.setScoringData(request.getScoringData());
        }
        if (request.getMinutesContent() != null) {
            existingSession.setMinutesContent(request.getMinutesContent());
        }
        existingSession.setStatus(request.getStatus());

        CommitteeSession saved = committeeSessionRepository.save(existingSession);

        log.info("[UPDATE-SESSION] Successfully updated committee session, sessionId={}", id);
        return committeeSessionMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE-SESSION] Deleting committee session, sessionId={}", id);

        if (!committeeSessionRepository.existsById(id)) {
            throw new ResourceNotFoundException("CommitteeSession", "id", id);
        }

        committeeSessionRepository.deleteById(id);
        log.info("[DELETE-SESSION] Successfully deleted committee session, sessionId={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public CommitteeSessionResponse findById(String id) {
        log.info("[FIND-SESSION-BY-ID] Finding committee session, sessionId={}", id);

        CommitteeSession session = committeeSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CommitteeSession", "id", id));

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
    public List<CommitteeSessionResponse> findByCommitteeId(String committeeId) {
        log.info("[FIND-BY-COMMITTEE] Finding sessions by committee, committeeId={}", committeeId);

        List<CommitteeSession> sessions = committeeSessionRepository.findByCommitteeIdOrderBySessionNumberAsc(committeeId);

        return sessions.stream()
                .map(committeeSessionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<CommitteeSessionResponse> findByCommitteeId(String committeeId, int page, int pageSize) {
        log.info("[FIND-BY-COMMITTEE-PAGINATED] Finding sessions by committee, committeeId={}, page={}, pageSize={}",
                committeeId, page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<CommitteeSession> sessions = committeeSessionRepository.findByCommitteeId(committeeId, pageable);

        return paginationService.paginate(
                sessions.map(committeeSessionMapper::toResponse)
        );
    }
}
