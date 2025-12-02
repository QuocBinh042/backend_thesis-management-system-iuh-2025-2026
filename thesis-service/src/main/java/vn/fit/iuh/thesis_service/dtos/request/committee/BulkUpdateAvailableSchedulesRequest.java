package vn.fit.iuh.thesis_service.dtos.request.committee;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkUpdateAvailableSchedulesRequest {
    private String committeeId;
    private List<MemberScheduleUpdate> memberSchedules;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MemberScheduleUpdate {
        private String userId;
        private List<AvailableScheduleRequest> availableSchedules;
    }
}
