package vn.fit.iuh.thesis_service.dtos.request.evaluation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.evaluation.CriteriaTemplateItem;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluationCriteriaRequest.java
 * @date 8/1/2025 9:22 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationCriteriaRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Faculty ID is required")
    private String facultyId;

    @NotNull(message = "Degree level is required")
    private DegreeLevel degreeLevel;

    private MasterTrack track;

    @NotNull(message = "Committee type is required")
    private CommitteeType committeeType;

    private Boolean defaultCriteria = false;

    private Boolean active = true;

    private List<CriteriaTemplateItem> criteriaList;

    private Double total;
}