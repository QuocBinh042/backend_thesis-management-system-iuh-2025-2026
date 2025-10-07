package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.CohortStatus;
import vn.fit.iuh.thesis_service.domain.Auditable;
import vn.fit.iuh.thesis_service.domain.academic.ProgramVersionInfo;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CohortCreateResponse.java
 * @date 8/15/2025 9:21 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CohortCreateResponse extends Auditable {
    private String id;
    private String name;
    private CohortStatus status;
    private Integer intakeYear;
    private Integer graduationYear;
    private Integer batch;
    private List<ProgramVersionInfo> programVersionInfo;

}