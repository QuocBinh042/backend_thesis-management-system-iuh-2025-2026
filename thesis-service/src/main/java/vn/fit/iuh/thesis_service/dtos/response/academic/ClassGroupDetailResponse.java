package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.domain.Auditable;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file ClassGroupDetailResponse.java
 * @date 8/10/2025 9:36 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassGroupDetailResponse extends Auditable {
    private String id;
    private String code;
    private String name;
    private String cohortId;
    private String cohortName;
    private String majorId;
    private String majorName;
    private Boolean active;
}