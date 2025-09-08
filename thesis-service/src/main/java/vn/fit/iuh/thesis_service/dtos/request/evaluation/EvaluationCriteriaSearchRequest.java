package vn.fit.iuh.thesis_service.dtos.request.evaluation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluationCriteriaSearchRequest.java
 * @date 8/31/2025 7:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationCriteriaSearchRequest {
    
    private DegreeLevel degreeLevel;
    
    private MasterTrack track;
    
    private CommitteeType type;
    
    private String majorId;
    
    private Boolean active;

    private String version;

}
