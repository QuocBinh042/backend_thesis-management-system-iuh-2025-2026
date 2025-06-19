package vn.fit.iuh.thesis_service.domain;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.fit.iuh.thesis_service.domain.value.MilestoneConfig;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Cohort.java
 * @date 6/6/2025 10:43 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "cohorts")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Cohort extends Auditable {
    @Id
    private String id;

    @Indexed
    @Field(name = "program_version_id")
    private String programVersionId;

    private String name;

    @Field(name = "intake_year")
    private Integer intakeYear;

    @Field(name = "graduation_year")
    private Integer graduationYear;

    @Field(name = "milestone_config")
    private MilestoneConfig milestoneConfig;

}
