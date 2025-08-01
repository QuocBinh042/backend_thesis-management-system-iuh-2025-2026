package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file PresentationSchedule.java
 * @date 8/1/2025 7:24 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class PresentationSchedule {

    @Field(name = "presentation_order")
    private Integer presentationOrder;

    @Field(name = "presentation_time")
    private LocalDateTime presentationTime;

    @Field(name = "preparation_time_minutes")
    private Integer preparationTimeMinutes;

    @Field(name = "presentation_duration_minutes")
    private Integer presentationDurationMinutes;

    private String notes;
}