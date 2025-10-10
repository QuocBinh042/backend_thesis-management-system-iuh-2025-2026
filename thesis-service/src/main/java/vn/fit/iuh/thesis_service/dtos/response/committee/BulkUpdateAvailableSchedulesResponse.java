package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkUpdateAvailableSchedulesResponse {
    private int totalUpdated;
    private int totalFailed;
    private List<UpdateResult> results;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateResult {
        private String memberId;
        private boolean success;
        private String message;
        private CommitteeMemberResponse memberResponse;
    }
}
