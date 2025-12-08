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
import vn.fit.iuh.thesis_service.dtos.response.user.InstructorAssignmentInfo;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorCommitteeDetailResponse {
    private String id;
    private String name;
    private String periodId;
    private String periodName;
    private CommitteeType committeeType;
    private CommitteeStatus status;
    private String note;
    private List<StudentAssignmentInfo> studentAssignments;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentAssignmentInfo {
        private String studentId;
        private String studentName;
        private String personCode;
        private String dateOfBirth;
        private Boolean gender;
        private String classGroup;
        private String topicTitle;
        private String topicTitleEn;
        private List<InstructorAssignmentInfo> instructors;
        private CommitteeRole assignedRole;
        private SessionStatus sessionStatus;
        private LocalDate scheduledDate;
        private TimeSlot timeSlot;
        private String scheduleInfoId;
        private List<CommitteeMemberRoleInfo> committeeMembers;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommitteeMemberRoleInfo {
        private String memberName;
        private List<String> degrees;
        private CommitteeRole role;
    }
}

