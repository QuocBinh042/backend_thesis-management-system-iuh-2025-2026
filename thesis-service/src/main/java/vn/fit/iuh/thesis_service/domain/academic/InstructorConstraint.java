package vn.fit.iuh.thesis_service.domain.academic;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import java.util.Map;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file InstructorConstraint.java
 * @date 6/7/2025 12:48 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@Document(collection = "instructor_constraints")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorConstraint {
    @Id
    private String id;

    /**
     * Giới hạn số học viên theo học hàm.
     * Với Master constraint, đây là giới hạn của Master;
     * Với Doctoral constraint, đây là giới hạn của Doctoral.
     */
    @Field(name = "max_students_per_degree")
    private Map<AcademicDegree, Integer> maxStudentsPerDegree;
}

