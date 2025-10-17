package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommitteeExportDataResponse {
    private String name;
    private List<CommitteeMember> members;
    
    private List<StudentSession> students;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommitteeMember {
        private String committeeMemberId;
        private String fullName;
        private List<String> degrees;
        private String organization;
        private String notes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberRole {
        private String committeeMemberId;
        private String fullName;
        private List<String> degrees;
        private String role;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentSession {
        private String personCode;
        private String fullName;
        private String classGroup;
        private String topicTitle;
        private String topicTitleEn;
        private List<Instructor> instructors;
        private String notes;
        private List<MemberRole> memberRoles;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Instructor {
        private String fullName;
        private List<String> degrees;
        private String guideMode;
    }
}
