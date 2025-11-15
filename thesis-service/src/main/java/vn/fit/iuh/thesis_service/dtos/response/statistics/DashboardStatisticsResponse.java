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
public class DashboardStatisticsResponse {
    private int totalStudents;
    private int totalTopics;
    private int totalCommittees;
    private int completedStudents;
    private int topicsRegistered;
    private int topicsPending;
    private int topicsApproved;
    private int topicsRejected;
    private int committeesActive;
    private int committeesScheduled;
    private int committeesCompleted;
    private int studentsRegistered;
    private int studentsActive;
}

