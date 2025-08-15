package vn.fit.iuh.thesis_service.domain.evaluation;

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
public class EvaluationCriteria extends Auditable {

    @Id
    private String id;

    private String name;

    @Field(name = "faculty_id")
    private String facultyId;

    @Field(name = "degree_level")
    private DegreeLevel degreeLevel;

    private MasterTrack track;

    @Field(name = "committee_type")
    private CommitteeType committeeType;

    @Field(name = "default_criteria")
    @Builder.Default
    private Boolean defaultCriteria = false;

    @Builder.Default
    private Boolean active = true;

    @Field(name = "criteria_list")
    @Builder.Default
    private List<CriteriaTemplateItem> criteriaList = new ArrayList<>();

    private Double total;
}