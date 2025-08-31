package vn.fit.iuh.thesis_service.services.evaluation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.EvaluationCriteriaRequest;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.EvaluationCriteriaSearchRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.EvaluationCriteriaResponse;
import vn.fit.iuh.thesis_service.domain.evaluation.EvaluationCriteria;
import vn.fit.iuh.thesis_service.exceptions.ResourceNotFoundException;
import vn.fit.iuh.thesis_service.mappers.evaluation.EvaluationCriteriaMapper;
import vn.fit.iuh.thesis_service.repositories.evaluation.EvaluationCriteriaRepository;
import vn.fit.iuh.thesis_service.services.PaginationService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluationCriteriaServiceImpl.java
 * @date 8/31/2025 6:46 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationCriteriaServiceImpl implements EvaluationCriteriaService {
    
    private final EvaluationCriteriaRepository evaluationCriteriaRepository;
    private final EvaluationCriteriaMapper evaluationCriteriaMapper;
    private final PaginationService paginationService;

    @Override
    @Transactional
    public EvaluationCriteriaResponse create(EvaluationCriteriaRequest request) {
        log.info("[CREATE-EVALUATION-CRITERIA] Creating evaluation criteria, name={}, type={}, degreeLevel={}",
                request.getName(), request.getType(), request.getDegreeLevel());

        EvaluationCriteria evaluationCriteria = evaluationCriteriaMapper.toEntity(request);
        EvaluationCriteria saved = evaluationCriteriaRepository.save(evaluationCriteria);

        log.info("[CREATE-EVALUATION-CRITERIA] Successfully created evaluation criteria, id={}", saved.getId());
        return evaluationCriteriaMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public EvaluationCriteriaResponse update(String id, EvaluationCriteriaRequest request) {
        log.info("[UPDATE-EVALUATION-CRITERIA] Updating evaluation criteria, id={}, name={}",
                id, request.getName());

        EvaluationCriteria existingCriteria = evaluationCriteriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evaluation criteria", "id", id));

        existingCriteria.setName(request.getName());
        existingCriteria.setType(request.getType());
        existingCriteria.setDegreeLevel(request.getDegreeLevel());
        existingCriteria.setTrack(request.getTrack());
        existingCriteria.setActive(request.getActive());
        existingCriteria.setCriteriaList(request.getCriteriaList());

        EvaluationCriteria saved = evaluationCriteriaRepository.save(existingCriteria);

        log.info("[UPDATE-EVALUATION-CRITERIA] Successfully updated evaluation criteria, id={}", saved.getId());
        return evaluationCriteriaMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.info("[DELETE-EVALUATION-CRITERIA] Deleting evaluation criteria, id={}", id);

        if (!evaluationCriteriaRepository.existsById(id)) {
            log.warn("[DELETE-EVALUATION-CRITERIA] Evaluation criteria not found, id={}", id);
            throw new ResourceNotFoundException("Evaluation criteria", "id", id);
        }

        evaluationCriteriaRepository.deleteById(id);
        log.info("[DELETE-EVALUATION-CRITERIA] Successfully deleted evaluation criteria, id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public EvaluationCriteriaResponse findById(String id) {
        log.info("[FIND-EVALUATION-CRITERIA-BY-ID] Finding evaluation criteria, id={}", id);

        EvaluationCriteria evaluationCriteria = evaluationCriteriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evaluation criteria", "id", id));

        log.debug("[FIND-EVALUATION-CRITERIA-BY-ID] Found evaluation criteria, id={}, name={}", 
                id, evaluationCriteria.getName());
        return evaluationCriteriaMapper.toResponse(evaluationCriteria);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginationResponse<EvaluationCriteriaResponse> findAll(int page, int pageSize) {
        log.info("[FIND-ALL-EVALUATION-CRITERIA] Finding all evaluation criteria, page={}, pageSize={}", page, pageSize);

        Pageable pageable = paginationService.createPageable(page, pageSize);
        Page<EvaluationCriteria> criteriaPage = evaluationCriteriaRepository.findAll(pageable);

        log.info("[FIND-ALL-EVALUATION-CRITERIA] Found evaluation criteria, totalElements={}, currentPage={}, totalPages={}",
                criteriaPage.getTotalElements(), criteriaPage.getNumber() + 1, criteriaPage.getTotalPages());

        return paginationService.paginate(
                criteriaPage.map(evaluationCriteriaMapper::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluationCriteriaResponse> findByDegreeLevel(DegreeLevel degreeLevel) {
        log.info("[FIND-BY-DEGREE-LEVEL] Finding evaluation criteria by degree level: {}", degreeLevel);
        
        List<EvaluationCriteria> criteria = evaluationCriteriaRepository.findByDegreeLevel(degreeLevel);
        
        log.info("[FIND-BY-DEGREE-LEVEL] Found {} evaluation criteria for degree level: {}", 
                criteria.size(), degreeLevel);
        
        return criteria.stream()
                .map(evaluationCriteriaMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EvaluationCriteriaResponse> search(EvaluationCriteriaSearchRequest searchRequest) {
        log.info("[SEARCH-EVALUATION-CRITERIA] Searching evaluation criteria with filters: degreeLevel={}, track={}, type={}, majorId={}, active={}",
                searchRequest.getDegreeLevel(), searchRequest.getTrack(), searchRequest.getType(), 
                searchRequest.getMajorId(), searchRequest.getActive());

        List<EvaluationCriteria> results = evaluationCriteriaRepository.findAll().stream()
                .filter(criteria -> {
                    // Filter by degree level
                    if (searchRequest.getDegreeLevel() != null && 
                        !searchRequest.getDegreeLevel().equals(criteria.getDegreeLevel())) {
                        return false;
                    }
                    
                    // Filter by track
                    if (searchRequest.getTrack() != null && 
                        !searchRequest.getTrack().equals(criteria.getTrack())) {
                        return false;
                    }

                    if (searchRequest.getType() != null &&
                            !searchRequest.getType().equals(criteria.getType())) {
                        return false;
                    }
                    
                    // Filter by major ID
                    if (searchRequest.getMajorId() != null && !searchRequest.getMajorId().isBlank() && 
                        !searchRequest.getMajorId().equals(criteria.getMajorId())) {
                        return false;
                    }
                    
                    // Filter by active status
                    if (searchRequest.getActive() != null && 
                        !searchRequest.getActive().equals(criteria.getActive())) {
                        return false;
                    }
                    
                    return true;
                })
                .toList();

        log.info("[SEARCH-EVALUATION-CRITERIA] Found {} evaluation criteria matching search criteria", results.size());
        
        return results.stream()
                .map(evaluationCriteriaMapper::toResponse)
                .collect(Collectors.toList());
    }
}
