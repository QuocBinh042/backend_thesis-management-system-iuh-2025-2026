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
     * Tổng GV tối đa cho 1 hồ sơ
     */
    @Field(name = "max_instructors_per_student")
    private Integer maxInstructorsPerStudent;

    /**
     * Tối thiểu GV nội bộ
     */
    @Field(name = "min_internal_instructors")
    private Integer minInternalInstructors;

    /**
     * Tối đa GV nội bộ
     */
    @Field(name = "max_internal_instructors")
    private Integer maxInternalInstructors;

    /**
     * Cho phép GV ngoài trường
     */
    @Field(name = "allow_external_instructors")
    private Boolean allowExternalInstructors;
}
