package vn.fit.iuh.thesis_service.domain.academic;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;  
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;
import vn.fit.iuh.thesis_service.domain.Auditable;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Program.java
 * @date 6/3/2025 11:53 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Document (collection = "programs")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Program extends Auditable {
    @Id
    private String id;

    @Field(name = "degree_level")
    private DegreeLevel degreeLevel;

    @Field(name = "track")
    private MasterTrack track;

    private String name;

    private String description;

    @Field(name = "version_ids")
    private List<String> versionIds;

}
