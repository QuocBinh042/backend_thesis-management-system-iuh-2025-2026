package vn.fit.iuh.thesis_service.domain.academic;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroup.java
 * @date 6/10/2025 1:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document("class_groups")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ClassGroup {
    @Id
    private String id;

    @Indexed(unique = true)
    private String code;

    private String name;

    @Field(name = "cohort_id")
    private String cohortId;

    @Field(name = "major_id")
    private String majorId;

    @Field(name = "active")
    private Boolean active;

    @Field(name = "master_track")
    private MasterTrack masterTrack;

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;

}
