package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;
import vn.fit.iuh.thesis_service.dtos.response.academic.TopicResponse;
import vn.fit.iuh.thesis_service.dtos.response.user.StudentInfoResponse;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentTopicApprovalResponse {
    private String id;
    private String registrationId;
    private StudentInfoResponse student;
    private List<InstructorBasicTopicInfo> instructors;
    private TopicResponse topic;
    private String thesisWorkDirection;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InstructorBasicTopicInfo {
        private String fullName;
        private List<String> degrees;
        private GuidanceMode mode;
        private String thesisWorkDirection;
    }
}

