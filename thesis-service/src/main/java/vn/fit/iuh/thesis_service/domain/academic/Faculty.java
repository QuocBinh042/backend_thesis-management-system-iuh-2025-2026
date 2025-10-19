package vn.fit.iuh.thesis_service.domain.academic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file Faculty.java
 * @date 6/12/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document("faculties")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Faculty {
    @Id
    private String id;

    @Indexed(unique = true)
    private String code;

    @Indexed(unique = true)
    private String name;

    private String description;

    @Field(name = "active")
    @Builder.Default
    private Boolean active = true;

    @Builder.Default
    private List<String> majors = new ArrayList<>();

    @CreatedDate
    @Field("created_at")
    private Instant createdAt;
} 