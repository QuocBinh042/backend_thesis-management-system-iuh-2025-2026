package vn.fit.iuh.thesis_service.dtos.request;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.value.ProgramEntry;
import vn.fit.iuh.thesis_service.domain.value.StageConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramSelectOptionsByProgramEntriesAndCohortIdRequest.java
 * @date 6/22/2025 1:34 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProgramSelectOptionsByProgramEntriesAndCohortIdRequest {
    private String cohortId;
    private List<ProgramEntry> programEntryId;
}
