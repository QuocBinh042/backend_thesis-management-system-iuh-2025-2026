package vn.fit.iuh.thesis_service.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorSupervisorSummaryResponse {
    private String id;
    private String personCode;
    private String fullName;
    private String email;
    private String organization;
    private String position;
    private List<String> degrees;
    private Boolean isInternal;
    private String facultyName;
    private double masterCount;
    private double doctoralCount;
} 