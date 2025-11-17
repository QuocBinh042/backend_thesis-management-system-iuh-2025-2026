package vn.fit.iuh.thesis_service.controllers.statistics;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.DegreeLevel;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeParticipantListResponse;
import vn.fit.iuh.thesis_service.dtos.response.committee.CommitteeParticipantStatisticsResponse;
import vn.fit.iuh.thesis_service.dtos.response.statistics.CommitteeCalendarDayResponse;
import vn.fit.iuh.thesis_service.dtos.response.statistics.DashboardStatisticsResponse;
import vn.fit.iuh.thesis_service.services.committee.CommitteeService;
import vn.fit.iuh.thesis_service.services.statistics.DashboardStatisticsService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping({ "/statistics" })
public class StatisticsController {

        private final CommitteeService committeeService;
        private final DashboardStatisticsService dashboardStatisticsService;

        @GetMapping("/committee-participants/summary")
        public ResponseEntity<CommitteeParticipantStatisticsResponse> getParticipantStatistics(
                        @RequestParam(name = "degreeLevel") DegreeLevel degreeLevel,
                        @RequestParam(name = "committeeType") CommitteeType committeeType,
                        @RequestParam(name = "cohortId") String cohortId,
                        @RequestParam(name = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                        @RequestParam(name = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
                CommitteeParticipantStatisticsResponse response = committeeService.getParticipantStatistics(
                                degreeLevel, committeeType, cohortId, fromDate, toDate);
                return ResponseEntity.ok(response);
        }

        @GetMapping("/committee-participants/list")
        public ResponseEntity<CommitteeParticipantListResponse> getParticipantList(
                        @RequestParam(name = "degreeLevel") DegreeLevel degreeLevel,
                        @RequestParam(name = "committeeType") CommitteeType committeeType,
                        @RequestParam(name = "cohortId") String cohortId,
                        @RequestParam(name = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                        @RequestParam(name = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                        @RequestParam(name = "page", defaultValue = "0") int page,
                        @RequestParam(name = "size", defaultValue = "10") int size) {
                CommitteeParticipantListResponse response = committeeService.getParticipantList(
                                degreeLevel, committeeType, cohortId, fromDate, toDate, page, size);
                return ResponseEntity.ok(response);
        }

        @GetMapping("/dashboard")
        public ResponseEntity<DashboardStatisticsResponse> getDashboardStatistics(
                        @RequestParam(name = "majorId") String majorId,
                        @RequestParam(name = "cohortId") String cohortId) {
                return ResponseEntity.ok(dashboardStatisticsService.getDashboardStatistics(majorId, cohortId));
        }

        @GetMapping("/committee-calendar")
        public ResponseEntity<List<CommitteeCalendarDayResponse>> getCommitteeCalendar(
                        @RequestParam(name = "majorId") String majorId,
                        @RequestParam(name = "cohortId") String cohortId,
                        @RequestParam(name = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                        @RequestParam(name = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
                return ResponseEntity.ok(
                                dashboardStatisticsService.getCommitteeCalendar(majorId, cohortId, fromDate, toDate));
        }
}
