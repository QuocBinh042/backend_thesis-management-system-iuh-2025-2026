package vn.fit.iuh.thesis_service.dtos.request.registration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorRemoveSupervisorsToPeriodRequest.java
 * @date 6/27/2025 5:14 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupervisorRemoveSupervisorsToPeriodRequest {
    private String id;
    private List<String> supervisorIds;
}
