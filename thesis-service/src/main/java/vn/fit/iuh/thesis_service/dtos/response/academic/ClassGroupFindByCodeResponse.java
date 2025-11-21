package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.MasterTrack;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupFindByNameResponse.java
 * @date 6/17/2025 2:04 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClassGroupFindByCodeResponse {
    private String id;
    private String code;
    private String name;
    private String cohortId;
    private String majorId;
    private Boolean active;
    private MasterTrack masterTrack;
}
