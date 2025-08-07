package vn.fit.iuh.thesis_service.dtos.response.academic;

import lombok.*;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupervisorConstraintResponse {
    private String id;
    private Integer maxSupervisorsPerStudent;
    private Boolean internalSupervisorRequired;
    private Map<AcademicDegree, Integer> maxStudentsPerDegree;
}
