package vn.fit.iuh.thesis_service.services.statistics.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeRegistrationPeriod;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.response.statistics.DashboardStatisticsResponse;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.services.UserTransformationService;
import vn.fit.iuh.thesis_service.services.statistics.DashboardStatisticsService;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardStatisticsServiceImpl implements DashboardStatisticsService {

    private final UserTransformationService userTransformationService;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final CommitteeRegistrationPeriodRepository committeeRegistrationPeriodRepository;
    private final CommitteeRepository committeeRepository;

    private static final EnumSet<AssignmentStatus> ACTIVE_ASSIGNMENT_STATUSES =
            EnumSet.of(AssignmentStatus.ASSIGNED, AssignmentStatus.APPROVED, AssignmentStatus.OFFICIAL);

    private static final EnumSet<CommitteeStatus> ACTIVE_COMMITTEE_STATUSES =
            EnumSet.of(CommitteeStatus.ACTIVE);

    private static final EnumSet<CommitteeStatus> SCHEDULED_COMMITTEE_STATUSES =
            EnumSet.of(CommitteeStatus.DRAFT);

    @Override
    public DashboardStatisticsResponse getDashboardStatistics(String majorId, String cohortId) {
        log.info("[DASHBOARD-STATISTICS] Fetching dashboard statistics for majorId={}, cohortId={}", majorId, cohortId);

        List<String> studentIds = userTransformationService.getStudentIdsByCohortAndMajor(cohortId, majorId);
        List<StudentRegistration> registrations = CollectionUtils.isEmpty(studentIds)
                ? List.of()
                : studentRegistrationRepository.findByStudentIdIn(studentIds);

        List<CommitteeRegistrationPeriod> periods = committeeRegistrationPeriodRepository.findByMajorIdAndCohortId(majorId, cohortId);
        List<Committee> committees = new ArrayList<>();
        for (CommitteeRegistrationPeriod period : periods) {
            committees.addAll(committeeRepository.findByPeriodId(period.getId()));
        }

        int totalStudents = studentIds.size();
        int totalTopics = registrations.size();
        int completedStudents = countByStatus(registrations, AssignmentStatus.ENDED);
        int topicsPending = countByStatus(registrations, AssignmentStatus.PENDING);
        int topicsApproved = registrations.size() - topicsPending - countByStatus(registrations, AssignmentStatus.REJECTED);
        int topicsRejected = countByStatus(registrations, AssignmentStatus.REJECTED);
        int studentsRegistered = registrations.size();
        int studentsActive = countByStatuses(registrations, ACTIVE_ASSIGNMENT_STATUSES);

        int totalCommittees = committees.size();
        int committeesActive = countCommitteesByStatuses(committees, ACTIVE_COMMITTEE_STATUSES);
        int committeesScheduled = countCommitteesByStatuses(committees, SCHEDULED_COMMITTEE_STATUSES);
        int committeesCompleted = (int) committees.stream()
                .filter(committee -> committee.getStatus() == CommitteeStatus.COMPLETED)
                .count();

        DashboardStatisticsResponse response = DashboardStatisticsResponse.builder()
                .totalStudents(totalStudents)
                .totalTopics(totalTopics)
                .totalCommittees(totalCommittees)
                .completedStudents(completedStudents)
                .topicsRegistered(totalTopics)
                .topicsPending(topicsPending)
                .topicsApproved(Math.max(topicsApproved, 0))
                .topicsRejected(topicsRejected)
                .committeesActive(committeesActive)
                .committeesScheduled(committeesScheduled)
                .committeesCompleted(committeesCompleted)
                .studentsRegistered(studentsRegistered)
                .studentsActive(studentsActive)
                .build();

        log.info("[DASHBOARD-STATISTICS] Computed dashboard statistics: {}", response);
        return response;
    }

    private int countByStatus(List<StudentRegistration> registrations, AssignmentStatus status) {
        return (int) registrations.stream()
                .filter(reg -> reg.getStatus() == status)
                .count();
    }

    private int countByStatuses(List<StudentRegistration> registrations, EnumSet<AssignmentStatus> statuses) {
        return (int) registrations.stream()
                .filter(reg -> reg.getStatus() != null && statuses.contains(reg.getStatus()))
                .count();
    }

    private int countCommitteesByStatuses(List<Committee> committees, EnumSet<CommitteeStatus> statuses) {
        return (int) committees.stream()
                .filter(committee -> committee.getStatus() != null && statuses.contains(committee.getStatus()))
                .count();
    }
}

