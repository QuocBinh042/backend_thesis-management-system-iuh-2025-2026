package vn.iuh.fit.identity.domain.request;

import lombok.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReqAssignRolePermisisonDTO.java
 * @date 6/11/2025 9:29 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReqAssignRolePermisisonDTO {
    private String roleId;
    private String permissionName;
    private boolean value;
}
