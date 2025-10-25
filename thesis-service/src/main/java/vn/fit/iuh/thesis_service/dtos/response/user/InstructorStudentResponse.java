package vn.fit.iuh.thesis_service.dtos.response.user;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.fit.iuh.thesis_service.constants.enums.AssignmentStatus;
import vn.fit.iuh.thesis_service.constants.enums.GuidanceMode;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorStudentResponse {
    private String studentId;
    private String personCode;
    private String fullName;
    private String email;
    private String classGroup;
    private GuidanceMode mode;
    private AssignmentStatus status;
    private String topicTitle;
    private String topicTitleEn;
    private String thesisWorkDirection;
    private LocalDate assignedDate;
    private LocalDate endedDate;

}

