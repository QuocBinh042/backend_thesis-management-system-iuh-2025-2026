package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.committee.DecisionInfo;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeFilterResponse.java
 * @date 8/13/2025 7:21 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommitteeFilterResponse {
    private String id;
    private String period;
    private DegreeLevel degreeLevel;
    private MasterTrack masterTrack;
    private CommitteeType type;
    private String code;
    private String name;
    private String facultyId;
    private List<String> studentIds;
    private List<String> memberIds;
    private CommitteeStatus status;
    private String note;
}