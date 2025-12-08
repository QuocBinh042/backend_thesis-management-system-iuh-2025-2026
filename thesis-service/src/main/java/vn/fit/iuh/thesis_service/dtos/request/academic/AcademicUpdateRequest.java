package vn.fit.iuh.thesis_service.dtos.request.academic;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.NotNull;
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
public class AcademicUpdateRequest {
    @NotNull(message = "Effective date is required")
    private Instant effectiveDate;
    
    private String organization;
    
    private String position;
    
    private List<AcademicDegree> degrees;
}

