package vn.fit.iuh.thesis_service.dtos.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder(toBuilder = false)
@NoArgsConstructor
@AllArgsConstructor
public class InstructorInfoResponse {
    private String id;
    private String personCode;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String organization;
    private String position;
    private Boolean isInternal;
    private Boolean isApproved;
    private List<String> degrees;
    private Double masterStudentCount;
    private Double doctoralStudentCount;
    private String thesisWorkDirection;
}


