package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeMember;
import vn.fit.iuh.thesis_service.domain.committee.DecisionInfo;

import java.util.List;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeResponse.java
 * @date 8/1/2025 9:23 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommitteeResponse {
    private String id;
    private String period;
    private DegreeLevel degreeLevel;
    private MasterTrack masterTrack;
    private CommitteeType type;
    private String code;
    private String name;

    private String facultyId;
    private List<String> studentIds;
    private List<CommitteeMember> members;
    private DecisionInfo establishmentDecision;
    private DecisionInfo resultDecision;
    private CommitteeStatus status;
    private String note;
}
