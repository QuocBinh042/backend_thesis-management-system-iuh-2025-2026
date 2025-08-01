package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.domain.Auditable;

import java.time.Instant;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file RegistrationPeriod.java
 * @date 6/12/2025 7:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "program_versions")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RegistrationPeriod extends Auditable {
    @Id
    private String id;

    private String code;

    private String name;

    private StageKey type;

    @Field(name = "degree_levels")
    private List<DegreeLevel> degreeLevels;

    @Field(name = "cohort_ids")
    private List<String> cohortIds;

    @Field(name = "start_date")
    private Instant startDate;

    @Field(name = "end_date")
    private Instant endDate;

    @Field(name = "student_ids")
    private List<String> studentIds;
}
