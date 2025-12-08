package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeRole;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.constants.enums.SessionStatus;
import vn.fit.iuh.thesis_service.constants.enums.TimeSlot;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorCommitteeResponse {
    private String id;
    private String name;
    private String periodId;
    private String periodName;
    private CommitteeType committeeType;
    private CommitteeStatus status;
    private String note;
    private List<String> roles;
    private List<StudentSessionInfo> studentSessions;
    private ScheduleInfo schedule;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentSessionInfo {
        private String studentId;
        private String studentName;
        private String personCode;
        private String topicTitle;
        private CommitteeRole assignedRole;
        private SessionStatus sessionStatus;
        private LocalDate scheduledDate;
        private TimeSlot timeSlot;
        private String scheduleInfoId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScheduleInfo {
        private String id;
        private LocalDate scheduledDate;
        private TimeSlot timeSlot;
        private String status;
    }
}

