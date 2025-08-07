package vn.fit.iuh.thesis_service.domain.committee;

import lombok.*;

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
public class ScheduleInfo {

    private LocalDate scheduledDate;

    private String location;

    private String notes;

    private String room;

    private String building;

    private String address;
}