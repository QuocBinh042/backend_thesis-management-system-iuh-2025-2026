package vn.fit.iuh.thesis_service.domain.evaluation;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file EvaluationCriteria.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "evaluation_criteria")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class EvaluationCriteria{

    @Id
    private String id;

    private String name;

    private CommitteeType type;

    @Field(name = "degree_level")
    private DegreeLevel degreeLevel;

    private MasterTrack track;

    @Field(name = "major_id")
    private String majorId;

    private String version;

    @Builder.Default
    private Boolean active = true;

    @Field(name = "criteria_list")
    @Builder.Default
    private List<CriteriaItem> criteriaList = new ArrayList<>();

    @Field("created_at")
    private Instant createdAt;

}