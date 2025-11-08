package vn.fit.iuh.thesis_service.dtos.response.registration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.CommitteeType;
import vn.fit.iuh.thesis_service.domain.registration.ApprovalHistory;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommitteeApprovalDetailResponse {
    private String id;
    private String studentId;
    private String personCode;
    private String fullName;
    private String dateOfBirth;
    private String classGroup;
    private Boolean gender;
    private String email;
    
    private String topicTitle;
    private String topicTitleEn;
    private String thesisWorkDirection;
    
    private List<InstructorBasicInfo> instructors;
    
    private String approvalId;
    private String periodId;
    private CommitteeType approvalType;
    private AssignmentStatus approvalStatus;
    private List<String> submitData;
    private List<ApprovalHistory> approvalHistory;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InstructorBasicInfo {
        private String instructorName;
        private List<String> degrees;
        private String mode;
        private String organization;
    }
}

