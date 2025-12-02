package vn.fit.iuh.thesis_service.dtos.request.committee;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class BulkUpdateMemberScoresRequest {
    @NotNull
    private String committeeId;
    @NotNull
    private List<StudentMemberScores> studentScores;

    @Data
    public static class StudentMemberScores {
        @NotNull
        private String studentId;
        @NotNull
        private List<MemberScore> memberScores;
        private String scoringNotes;  // Ghi chú đánh giá
        private String protocolFileId;  // File biên bản - minh chứng

        @Data
        public static class MemberScore {
            @NotNull
            private String committeeMemberId;
            @NotNull
            private Double finalScore;
        }
    }
}
