package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.ScheduleStatus;
import vn.fit.iuh.thesis_service.constants.enums.TimeSlot;

import java.time.LocalDate;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ScheduleInfo.java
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
@Document(collection = "schedule_info")
public class ScheduleInfo {
    @Id
    private String id;

    @Field(name = "committee_id")
    private String committeeId;

    @Field(name = "scheduled_date")
    private LocalDate scheduledDate;

    @Field(name = "time_slot")
    private TimeSlot timeSlot;

    private ScheduleStatus status;
}