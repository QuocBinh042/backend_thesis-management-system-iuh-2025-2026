package vn.iuh.fit.identity.domain.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReqCreateAccountDepartmentDTO.java
 * @date 7/6/2025 1:22 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReqCreateAccountDepartmentDTO {
    private String facultyId;
    private Integer quantity;
}
