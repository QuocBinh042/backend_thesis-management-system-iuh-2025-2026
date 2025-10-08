package vn.fit.iuh.thesis_service.dtos.response.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentInfoResponse {
    private String id;
    private String personCode;
    private String fullName;
    private String dateOfBirth;
    private String classGroup;
    private Boolean gender;
    private String email;
}
