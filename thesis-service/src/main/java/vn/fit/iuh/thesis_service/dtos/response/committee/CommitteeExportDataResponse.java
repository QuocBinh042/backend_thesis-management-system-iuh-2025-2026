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
    // Committee info
    private String name;
    private List<CommitteeMember> members;
    private String note;
    
    // Topic info
    private String topicTitle;
    private String topicTitleEn;
        
    // Instructor info
    private List<Instructor> instructors;
    
    // Student info
    private String personCode;
    private String fullName;
    private String classGroup;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommitteeMember {
        private String fullName;
        private String role;
        private List<String> degrees;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Instructor {
        private String fullName;
        private List<String> degrees;
    }
}
