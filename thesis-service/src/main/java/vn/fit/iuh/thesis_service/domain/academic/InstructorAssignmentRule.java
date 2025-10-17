package vn.fit.iuh.thesis_service.domain.academic;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorAssignmentRule.java
 * @date 7/8/2025 10:03 PM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class InstructorAssignmentRule {

    /**
     * Số lượng tối đa
     */
    @Field(name = "max_count")
    private Integer maxCount;

    /**
     * Số lượng người trong trường
     */
    @Field(name = "internal_count")
    private Integer internalCount;

    /**
     * Số lượng người ngoài trường
     */
    @Field(name = "external_count")
    private Integer externalCount;
}
