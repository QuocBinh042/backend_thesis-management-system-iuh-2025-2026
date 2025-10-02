package vn.iuh.fit.identity.domain.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ReqUpdateCommitteeMemberDTO.java
 * @date 2/10/2025 2:10 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReqUpdateCommitteeMemberDTO {
    @NotNull(message = "Danh sách user IDs không được để trống")
    @NotEmpty(message = "Danh sách user IDs không được rỗng")
    private List<String> userIds;
}
