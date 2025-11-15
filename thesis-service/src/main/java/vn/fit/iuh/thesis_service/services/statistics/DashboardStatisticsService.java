package vn.fit.iuh.thesis_service.services.statistics;

import vn.fit.iuh.thesis_service.dtos.response.statistics.CommitteeCalendarDayResponse;
import vn.fit.iuh.thesis_service.dtos.response.statistics.DashboardStatisticsResponse;

import java.time.LocalDate;
import java.util.List;

public interface DashboardStatisticsService {
    DashboardStatisticsResponse getDashboardStatistics(String majorId, String cohortId);

    List<CommitteeCalendarDayResponse> getCommitteeCalendar(String majorId, String cohortId, LocalDate fromDate, LocalDate toDate);
}

