package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.DecisionStatus;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file DecisionInfo.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class DecisionInfo {

    private String decisionNumber;

    private DecisionType decisionType;

    private LocalDate decisionDate;

    private String issuedBy;

    private String content;

    @Builder.Default
    private List<String> applicableStudents = new ArrayList<>();

    @Builder.Default
    private List<String> excludedStudents = new ArrayList<>();

    private DecisionStatus status;

    private String attribute;
}