package vn.fit.iuh.thesis_service.dtos.response.evaluation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.Auditable;
import vn.fit.iuh.thesis_service.domain.evaluation.CriteriaItem;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluationCriteriaResponse.java
 * @date 8/1/2025 9:21 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EvaluationCriteriaResponse extends Auditable {
    private String id;
    private String name;
    private CommitteeType type;
    private DegreeLevel degreeLevel;
    private MasterTrack track;
    private String majorId;
    private Boolean active;
    private String version;
    private List<CriteriaItem> criteriaList;
}
