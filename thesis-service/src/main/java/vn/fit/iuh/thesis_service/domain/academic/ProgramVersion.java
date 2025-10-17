package vn.fit.iuh.thesis_service.domain.academic;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.annotation.CreatedDate;

import vn.fit.iuh.thesis_service.domain.committee.CommitteeRules;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceModeValue;

import java.time.Instant;
import java.util.List;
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

    @Field("degree_level")
    private DegreeLevel degreeLevel;

    private MasterTrack track;

    private String name;

    @Field("program_name")
    private String programName;

    private boolean active;

    @Field(name = "regulation_document")
    private String regulationDocument;
   
    @CreatedDate
    @Field("created_at")
    private Instant createdAt;

    @Field(name = "stage_meta")
    private List<StageMeta> stageMeta;

    @Field(name = "committee_rules")
    private List<CommitteeRules> committeeRules;

    @Field(name = "instructor_constraint_id")
    private String instructorConstraintId;

    @Field(name ="instructor_assignment_rule")
    private InstructorAssignmentRule instructorAssignmentRule;

    @Field(name = "guidance_values")
    private Map<GuidanceModeValue, GuidanceValue> guidanceValues;

    @Field(name = "review_policy")
    private ReviewPolicy reviewPolicy;

}
