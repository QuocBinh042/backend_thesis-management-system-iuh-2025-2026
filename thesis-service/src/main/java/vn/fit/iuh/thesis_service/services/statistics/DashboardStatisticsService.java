package vn.fit.iuh.thesis_service.services.statistics;

import vn.fit.iuh.thesis_service.dtos.response.statistics.DashboardStatisticsResponse;

public interface DashboardStatisticsService {
    DashboardStatisticsResponse getDashboardStatistics(String majorId, String cohortId);
}

