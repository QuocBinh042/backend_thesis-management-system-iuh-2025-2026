package vn.fit.iuh.thesis_service.dtos.request.evaluation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.evaluation.CriteriaItem;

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

    private String name;

    private CommitteeType type;

    private DegreeLevel degreeLevel;

    private MasterTrack track;

    private Boolean active;

    private String version;

    private List<CriteriaItem> criteriaList;

}