package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.StageKey;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Timeline overview for student progress tracking.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentTimelineOverviewResponse {
    private String studentId;
    private String registrationId;
    private StudentRegistrationInstructorDetailResponse registrationDetail;
    private List<StageTimelineInfo> stages;
    private Map<StageKey, LocalDate> stageDeadlines;
    private List<String> extensionIds;
    private String programVersionId;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StageTimelineInfo {
        private StageKey stageKey;
        private String label;
        private Integer duration;
        private Integer order;
    }
}

