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
    private int stt;
    private List<CommitteeMemberExport> members;
    private String topicVn;
    private String topicEn;
    private List<String> instructor;
    private String student;
    private String classGroup;
    private String note;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommitteeMemberExport {
        private String name;
        private String role;
    }
}
