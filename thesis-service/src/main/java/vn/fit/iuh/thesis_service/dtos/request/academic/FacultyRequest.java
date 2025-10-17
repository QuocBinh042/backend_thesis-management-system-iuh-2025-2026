package vn.fit.iuh.thesis_service.dtos.request.academic;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file FacultyRequest.java
 * @date 6/12/2025 3:11 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacultyRequest {
    private String code;
    
    private String name;
    
    private String description;
    
    private Boolean active;
} 