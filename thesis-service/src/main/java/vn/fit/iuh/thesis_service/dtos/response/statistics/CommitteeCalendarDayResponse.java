package vn.fit.iuh.thesis_service.dtos.response.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommitteeCalendarDayResponse {
    private LocalDate date;
    private int totalCommittees;
    private int totalStudents;
    private List<CommitteeCalendarItemResponse> committees;
}

