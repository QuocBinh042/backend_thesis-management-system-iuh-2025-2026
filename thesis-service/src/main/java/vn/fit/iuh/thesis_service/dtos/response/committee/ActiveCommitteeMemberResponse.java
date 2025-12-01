package vn.fit.iuh.thesis_service.dtos.response.committee;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ActiveCommitteeMemberResponse {
    private String id;
    private String userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String organization;
    private Boolean isInternal;
    private List<String> degrees;
    private List<AvailableScheduleResponse> availableSchedules;
}
