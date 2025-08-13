package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.*;
import vn.fit.iuh.thesis_service.domain.Auditable;

import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Committee.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "committees")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Committee extends Auditable {
    @Id
    private String id;

    @Field (name = "period_id")
    private String period;

    @Field (name = "degree_level")
    private DegreeLevel degreeLevel;

    @Field (name = "master_track")
    private MasterTrack masterTrack;

    private CommitteeType type;

    private String name;

    private String code;

    @Field(name = "faculty_id")
    private String facultyId;

    @Field(name = "student_ids")
    @Builder.Default
    private List<String> studentIds = new ArrayList<>();

    @Builder.Default
    private List<CommitteeMember> members = new ArrayList<>();

    @Field(name = "establishment_decision")
    private DecisionInfo establishmentDecision;

    @Field(name = "result_decision")
    private DecisionInfo resultDecision;

    private CommitteeStatus status;

    private String note;

    @Builder.Default
    private List<DocumentAttachment> attachments = new ArrayList<>();
}