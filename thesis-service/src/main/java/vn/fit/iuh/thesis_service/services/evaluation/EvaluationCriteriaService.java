package vn.fit.iuh.thesis_service.services.evaluation;

import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.EvaluationCriteriaRequest;
import vn.fit.iuh.thesis_service.dtos.request.evaluation.EvaluationCriteriaSearchRequest;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.evaluation.EvaluationCriteriaResponse;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluationCriteriaService.java
 * @date 8/1/2025 9:09 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
public interface EvaluationCriteriaService {

    EvaluationCriteriaResponse create(EvaluationCriteriaRequest request);

    EvaluationCriteriaResponse update(String id, EvaluationCriteriaRequest request);

    void delete(String id);

    EvaluationCriteriaResponse findById(String id);

    PaginationResponse<EvaluationCriteriaResponse> findAll(int page, int pageSize);
    
    List<EvaluationCriteriaResponse> findByDegreeLevel(DegreeLevel degreeLevel);

    List<EvaluationCriteriaResponse> search(EvaluationCriteriaSearchRequest searchRequest);
}