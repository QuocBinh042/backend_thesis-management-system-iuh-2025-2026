package vn.fit.iuh.thesis_service.dtos.response.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommitteeCalendarItemResponse {
    private String committeeId;
    private String committeeName;
    private String committeeType;
    private String status;
    private Integer studentCount;
}

