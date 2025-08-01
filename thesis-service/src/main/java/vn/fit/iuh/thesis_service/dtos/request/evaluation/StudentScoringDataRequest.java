package vn.fit.iuh.thesis_service.dtos.request.evaluation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.domain.evaluation.EvaluatorScore;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentScoringDataRequest.java
 * @date 8/1/2025 9:19 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentScoringDataRequest {

    @NotBlank(message = "Student ID is required")
    private String studentId;

    private List<EvaluatorScore> evaluatorScores;

    private String calculationMethod;
}
