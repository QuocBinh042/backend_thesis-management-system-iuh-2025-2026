package vn.fit.iuh.thesis_service.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.value.CommitteeRulesByStage;
import vn.fit.iuh.thesis_service.domain.value.ReviewPolicy;
import vn.fit.iuh.thesis_service.domain.value.SupervisorConstraint;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ProgramConfigVersion.java
 * @date 6/4/2025 12:12 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "program_versions")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ProgramVersion extends Auditable {
    @Id
    private String id;

    @Indexed
    private String programId;

    private String name;

    private String intakePeriod;

    private boolean active;

    private String regulationDocument;

    private CommitteeRulesByStage committeeRulesByStage;

    private SupervisorConstraint supervisorConstraint;

    private ReviewPolicy reviewPolicy;

}
