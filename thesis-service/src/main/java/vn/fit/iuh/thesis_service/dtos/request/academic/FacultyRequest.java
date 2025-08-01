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
    @NotBlank(message = "Mã khoa không được để trống")
    @Size(min = 2, max = 20, message = "Mã khoa phải từ 2 đến 20 ký tự")
    @Pattern(regexp = "^[A-Z0-9_]+$", message = "Mã khoa chỉ được chứa chữ in hoa, số và dấu gạch dưới")
    private String code;
    
    @NotBlank(message = "Tên khoa không được để trống")
    @Size(min = 2, max = 100, message = "Tên khoa phải từ 2 đến 100 ký tự")
    private String name;
    
    @Size(max = 500, message = "Mô tả không được vượt quá 500 ký tự")
    private String description;
    
    private Boolean isActive;
} 