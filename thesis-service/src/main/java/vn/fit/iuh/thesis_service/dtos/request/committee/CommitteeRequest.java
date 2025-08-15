package vn.fit.iuh.thesis_service.dtos.request.committee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.committee.DecisionInfo;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeRequest.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommitteeRequest {

    @NotBlank(message = "Period is required")
    private String period;

    @NotNull(message = "Committee type is required")
    private CommitteeType type;

    private DegreeLevel degreeLevel;

    private MasterTrack masterTrack;

    private String name;

    private String code;

    @NotNull(message = "Faculty is required")
    private String facultyId;

    private List<String> studentIds;

    private DecisionInfo establishmentDecision;

    private DecisionInfo resultDecision;

    @NotNull(message = "Status is required")
    private CommitteeStatus status;

    private String note;
}