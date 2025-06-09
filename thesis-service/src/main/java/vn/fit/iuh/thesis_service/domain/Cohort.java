package vn.fit.iuh.thesis_service.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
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
public class Cohort extends Auditable {
    @Id
    private String id;

    @Indexed
    private String programVersionId;

    private String name;

    private Integer intakeYear;

    private Integer graduationYear;

    private MilestoneConfig milestoneConfig;

}
