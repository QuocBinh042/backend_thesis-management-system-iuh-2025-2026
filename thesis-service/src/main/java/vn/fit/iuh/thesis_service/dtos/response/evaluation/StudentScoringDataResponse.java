package vn.fit.iuh.thesis_service.dtos.response.evaluation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.domain.evaluation.EvaluatorScore;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentScoringDataResponse.java
 * @date 8/1/2025 9:18 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StudentScoringDataResponse {

    private String id;
    private String studentId;
    private List<EvaluatorScore> evaluatorScores;
    private String calculationMethod;
}