package vn.fit.iuh.thesis_service.dtos.request.committee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.SessionResult;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkUpdateSessionResultRequest {
    private String committeeId;
    private List<StudentResult> studentResults;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentResult {
        private String studentId;
        private SessionResult finalResult;
        private String scoringNotes;  // Ghi chú đánh giá
        private String protocolFileId;  // File biên bản - minh chứng
    }
}

