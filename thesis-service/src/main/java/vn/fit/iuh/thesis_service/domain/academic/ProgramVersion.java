package vn.fit.iuh.thesis_service.domain.academic;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.annotation.CreatedDate;
import vn.fit.iuh.thesis_service.domain.committee.CommitteeRulesByStage;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceModeValue;

import java.time.Instant;
import java.util.Map;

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
@Builder
public class ProgramVersion {
    @Id
    private String id;

    @Indexed
    @Field(name = "program_id")
    private String programId;

    @Field("degree_level")
    private DegreeLevel degreeLevel;

    @Field("track")
    private MasterTrack track;

    private String name;

    @Field(name = "active")
    private boolean active;

    @Field(name = "regulation_document")
    private String regulationDocument;

    @Field(name = "committee_rules_by_stage")
    private CommitteeRulesByStage committeeRulesByStage;

    @Field(name = "instructor_constraint_id")
    private String instructorConstraintId;

    @Field(name ="instructor_assignment_rule")
    private InstructorAssignmentRule instructorAssignmentRule;

    @Field(name = "review_policy")
    private ReviewPolicy reviewPolicy;

    @Field(name = "stage_meta")
    private Map<String, StageMeta> stageMeta;

    @Field(name = "guidance_values")
    private Map<GuidanceModeValue, GuidanceValue> guidanceValues;

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;
}
