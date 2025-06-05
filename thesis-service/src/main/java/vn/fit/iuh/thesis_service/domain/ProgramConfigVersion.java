package vn.fit.iuh.thesis_service.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramConfigVersion.java
 * @date 6/4/2025 12:12 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document (collection = "program_config_versions")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ProgramConfigVersion extends Auditable{
    @Id
    private String id;
    private String programId;
    private String version;
    private String semester;
    private MasterTrack track; // nullable với DOCTORAL
    private MilestoneConfig milestoneConfig;
    private CommitteeRulesByStage committeeRulesByStage;
}
