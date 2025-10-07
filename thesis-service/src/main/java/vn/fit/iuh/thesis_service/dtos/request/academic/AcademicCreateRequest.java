package vn.fit.iuh.thesis_service.dtos.request.academic;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AcademicCreateRequest {
    private String userId;
    private Instant effectiveDate;
    private String organization;
    private String position;
    private List<AcademicDegree> degrees;
}
