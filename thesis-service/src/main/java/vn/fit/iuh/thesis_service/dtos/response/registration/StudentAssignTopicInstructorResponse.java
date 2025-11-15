package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.DecisionType;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAssignTopicInstructorResponse {
    private String id;
    private String registrationId;
    private StudentInfoResponse student;
    private List<InstructorBasicInfo> instructors;
    private TopicBasicInfo topic;
    private LocalDate assignedDate;
    private LocalDate expectedEndDate;
    private LocalDate endedDate;
    private AssignmentStatus status;
    private DecisionInfo decision;
    private List<String> extensionIds;
    private Map<StageKey, LocalDate> stageDeadlines;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DecisionInfo {
        private String id;
        private String decisionNumber;
        private DecisionType decisionType;
        private LocalDate decisionDate;
        private String issuedBy;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InstructorBasicInfo {
        private String fullName;
        private List<String> degrees;
        private GuidanceMode mode;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopicBasicInfo {
        private String id;
        private String title;
        private String titleEn;
    }
}

