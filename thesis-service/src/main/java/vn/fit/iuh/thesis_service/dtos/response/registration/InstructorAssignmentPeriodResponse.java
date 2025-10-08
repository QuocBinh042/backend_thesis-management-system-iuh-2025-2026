package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.domain.Auditable;
import vn.fit.iuh.thesis_service.dtos.response.academic.PaginationResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorInfoResponse;

import java.time.Instant;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorAssignmentPeriodResponse.java
 * @date 7/1/2025 3:52 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InstructorAssignmentPeriodResponse{
    private String id;
    private String name;
    private Instant startDate;
    private Instant endDate;
    private String description;
    private PaginationResponse<InstructorInfoResponse> instructors;
    private Boolean enabled;
    private Instant createdAt;

} 