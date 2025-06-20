package vn.fit.iuh.thesis_service.domain;

import lombok.*;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.domain.value.MilestoneConfig;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramEntry.java
 * @date 6/19/2025 2:12 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndex(name = "pv_milestone_idx",
        def  = "{'program_version_id': 1}")
public class ProgramEntry {

    @Field("program_version_id")
    private String programVersionId;

    @Field("milestone_config")
    private MilestoneConfig milestoneConfig;
}
