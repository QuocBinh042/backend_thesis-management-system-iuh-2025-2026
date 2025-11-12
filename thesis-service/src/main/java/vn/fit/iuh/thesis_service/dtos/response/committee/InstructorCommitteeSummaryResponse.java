package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorCommitteeSummaryResponse {
    private String id;
    private String name;
    private String periodId;
    private String periodName;
    private CommitteeType committeeType;
    private CommitteeStatus status;
    private String note;
    private List<String> roles;
    private Integer studentCount;
    private LocalDate scheduleDate;
}

