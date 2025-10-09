package vn.fit.iuh.thesis_service.domain.registration;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.Auditable;

import java.time.Instant;
import java.util.ArrayList;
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
@Document(collection = "committee_registration_periods")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CommitteeRegistrationPeriod {
    @Id
    private String id;

    private String name;

    private CommitteeType type;

    @Field(name = "degree_level")
    private DegreeLevel degreeLevel;

    @Field(name = "track")
    private MasterTrack  masterTrack;

    @Field(name = "major_id")
    private String majorId;

    @Field(name = "cohort_id")
    private String cohortId;

    @Field(name = "start_date")
    private Instant startDate;

    @Field(name = "end_date")
    private Instant endDate;

    private String description;

    private Boolean enabled;

    @Field(name = "students")
    private List<String> studentIds = new ArrayList<>();

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;

}
