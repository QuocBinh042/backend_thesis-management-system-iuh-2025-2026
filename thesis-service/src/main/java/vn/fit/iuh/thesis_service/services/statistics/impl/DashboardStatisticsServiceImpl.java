package vn.fit.iuh.thesis_service.services.statistics.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.domain.committee.Committee;
import vn.fit.iuh.thesis_service.domain.committee.ScheduleInfo;
import vn.fit.iuh.thesis_service.domain.registration.CommitteeRegistrationPeriod;
import vn.fit.iuh.thesis_service.domain.registration.StudentRegistration;
import vn.fit.iuh.thesis_service.dtos.response.statistics.CommitteeCalendarDayResponse;
import vn.fit.iuh.thesis_service.dtos.response.statistics.CommitteeCalendarItemResponse;
import vn.fit.iuh.thesis_service.dtos.response.statistics.DashboardStatisticsResponse;
import vn.fit.iuh.thesis_service.repositories.committee.CommitteeRepository;
import vn.fit.iuh.thesis_service.repositories.committee.ScheduleInfoRepository;
import vn.fit.iuh.thesis_service.repositories.registration.CommitteeRegistrationPeriodRepository;
import vn.fit.iuh.thesis_service.repositories.registration.StudentRegistrationRepository;
import vn.fit.iuh.thesis_service.services.UserTransformationService;
import vn.fit.iuh.thesis_service.services.statistics.DashboardStatisticsService;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardStatisticsServiceImpl implements DashboardStatisticsService {

    private final UserTransformationService userTransformationService;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final CommitteeRegistrationPeriodRepository committeeRegistrationPeriodRepository;
    private final CommitteeRepository committeeRepository;
    private final ScheduleInfoRepository scheduleInfoRepository;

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
        List<Committee> committees = periods.isEmpty()
                ? List.of()
                : committeeRepository.findByPeriodIdIn(periods.stream().map(CommitteeRegistrationPeriod::getId).toList());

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

    @Override
    public List<CommitteeCalendarDayResponse> getCommitteeCalendar(String majorId, String cohortId, LocalDate fromDate, LocalDate toDate) {
        log.info("[DASHBOARD-CALENDAR] Fetching calendar for majorId={}, cohortId={}, from={}, to={}",
                majorId, cohortId, fromDate, toDate);

        LocalDate start = fromDate != null ? fromDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = toDate != null ? toDate : start.plusMonths(1).minusDays(1);

        List<CommitteeRegistrationPeriod> periods = committeeRegistrationPeriodRepository.findByMajorIdAndCohortId(majorId, cohortId);
        if (periods.isEmpty()) {
            return List.of();
        }

        Map<String, CommitteeRegistrationPeriod> periodMap = periods.stream()
                .collect(Collectors.toMap(CommitteeRegistrationPeriod::getId, period -> period));

        List<Committee> committees = committeeRepository.findByPeriodIdIn(periodMap.keySet().stream().toList());
        if (committees.isEmpty()) {
            return List.of();
        }

        Map<String, Committee> committeeMap = committees.stream()
                .collect(Collectors.toMap(Committee::getId, committee -> committee));

        List<ScheduleInfo> schedules = scheduleInfoRepository.findByScheduledDateBetween(start, end);

        Map<LocalDate, List<CommitteeCalendarItemResponse>> grouped = new HashMap<>();
        for (ScheduleInfo scheduleInfo : schedules) {
            Committee committee = committeeMap.get(scheduleInfo.getCommitteeId());
            if (committee == null) {
                continue;
            }
            CommitteeRegistrationPeriod period = periodMap.get(committee.getPeriodId());

            CommitteeCalendarItemResponse item = CommitteeCalendarItemResponse.builder()
                    .committeeId(committee.getId())
                    .committeeName(committee.getName())
                    .committeeType(period != null && period.getType() != null ? period.getType().name() : null)
                    .status(committee.getStatus() != null ? committee.getStatus().name() : null)
                    .studentCount(committee.getStudentIds() != null ? committee.getStudentIds().size() : 0)
                    .build();

            grouped.computeIfAbsent(scheduleInfo.getScheduledDate(), key -> new java.util.ArrayList<>()).add(item);
        }

        return grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    int totalStudents = entry.getValue().stream()
                            .mapToInt(item -> item.getStudentCount() != null ? item.getStudentCount() : 0)
                            .sum();
                    return CommitteeCalendarDayResponse.builder()
                            .date(entry.getKey())
                            .totalCommittees(entry.getValue().size())
                            .totalStudents(totalStudents)
                            .committees(entry.getValue())
                            .build();
                })
                .toList();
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

