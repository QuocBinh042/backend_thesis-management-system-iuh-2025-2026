package vn.fit.iuh.thesis_service.dtos.request.registration;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file StudentInstructorPair.java
 * @date 10/23/2025
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentInstructorPairRequest {
    private String studentId;
    private List<InstructorAssignmentDetailRequest> instructors;
    
    @JsonProperty("isUpdate")
    private boolean isUpdate = false; // true = replace existing assignments, false = create new
}

