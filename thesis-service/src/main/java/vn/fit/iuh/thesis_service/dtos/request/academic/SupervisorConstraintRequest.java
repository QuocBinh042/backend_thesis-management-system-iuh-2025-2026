package vn.fit.iuh.thesis_service.dtos.request.academic;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupervisorConstraintRequest {
    private Integer maxSupervisorsPerStudent;
    private Boolean internalSupervisorRequired;
    private Map<AcademicDegree, Integer> maxStudentsPerDegree;
}
