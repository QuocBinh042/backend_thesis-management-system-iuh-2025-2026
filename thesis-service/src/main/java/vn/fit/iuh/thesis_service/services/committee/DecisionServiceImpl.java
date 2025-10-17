package vn.fit.iuh.thesis_service.services.committee;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.domain.committee.Decision;
import vn.fit.iuh.thesis_service.dtos.request.committee.DecisionRequest;
import vn.fit.iuh.thesis_service.dtos.response.common.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.DecisionResponse;
import vn.fit.iuh.thesis_service.mappers.committee.DecisionMapper;
import vn.fit.iuh.thesis_service.repositories.committee.DecisionRepository;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.List;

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
                }
                log.info("Successfully updated {} committees status to ACTIVE", draftCommittees.size());
            } catch (Exception e) {
                log.error("Error updating committee status: {}", e.getMessage());
            }
        }
        
        return decisionMapper.toResponse(saved);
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
