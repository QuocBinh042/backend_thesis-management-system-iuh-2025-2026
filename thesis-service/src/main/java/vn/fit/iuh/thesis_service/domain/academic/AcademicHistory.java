package vn.fit.iuh.thesis_service.domain.academic;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.fit.iuh.thesis_service.constants.enums.AcademicDegree;
import vn.fit.iuh.thesis_service.domain.Auditable;

@Document("academic_histories")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class AcademicHistory extends Auditable {
    @Id
    private String id;
    private String userId;
    private Instant effectiveDate;
    private String organization;
    private String position;
    private List<AcademicDegree> degrees;
}
