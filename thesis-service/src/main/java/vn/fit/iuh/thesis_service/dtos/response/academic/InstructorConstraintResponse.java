package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorConstraintResponse {
    private String id;
    private Integer maxInstructorsPerStudent;
    private Boolean internalInstructorRequired;
    private Map<AcademicDegree, Integer> maxStudentsPerDegree;
}
