package vn.iuh.fit.identity.domain.response;

import lombok.*;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ResCreateAccountDepartmentDTO.java
 * @date 7/6/2025 1:23 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResCreateAccountDepartmentDTO {
    private String username;
    private String facultyId;
}
