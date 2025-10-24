package vn.fit.iuh.thesis_service.dtos.request.registration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file CommitteeApprovalCreateRequest.java
 * @date 10/24/2025 12:00 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommitteeApprovalCreateRequest {
    
    @NotBlank(message = "Period ID is required")
    private String periodId;
    
    @NotBlank(message = "Student ID is required")
    private String studentId;
    
    @NotNull(message = "Approval type is required")
    private CommitteeType approvalType;
    
    private List<String> submitData;
    
    private AssignmentStatus status;
}

