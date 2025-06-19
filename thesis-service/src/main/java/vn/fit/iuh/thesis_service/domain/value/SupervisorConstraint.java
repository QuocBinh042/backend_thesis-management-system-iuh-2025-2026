package vn.fit.iuh.thesis_service.domain.value;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.domain.Auditable;
import org.springframework.data.mongodb.core.mapping.Field;
import java.util.EnumMap;
import java.util.Map;
/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SupervisorConstraint.java
 * @date 6/7/2025 12:48 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class SupervisorConstraint extends Auditable {

    /** Tối đa tổng số GV hướng dẫn cho 1 học viên (chính + phụ) */
    @Field(name = "max_supervisors_per_student")
    private Integer maxSupervisorsPerStudent;

    /** Bắt buộc phải có ít nhất 1 giảng viên cơ hữu (trong trường) */
    @Field(name = "internal_supervisor_required")
    private Boolean internalSupervisorRequired;

    /**
     * Giới hạn số học viên theo học hàm.
     * Với Master constraint, đây là giới hạn của Master;
     * Với Doctoral constraint, đây là giới hạn của Doctoral.
     */
    @Field(name = "max_students_per_degree")
    private Map<AcademicDegree, Integer> maxStudentsPerDegree = new EnumMap<>(AcademicDegree.class);

}

