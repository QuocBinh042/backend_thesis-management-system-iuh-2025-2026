package vn.iuh.fit.identity.domain.response;

import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.identity.constants.AcademicDegree;
import vn.iuh.fit.identity.domain.Auditable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResInstructorByIdDTO {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private String facultyId;
    private String facultyName;
    private String facultyCode;
    private String phoneNumber;
    private Boolean enabled;
    private List<String> roles;
    private String organization;
    private String position;
    private String thesisWorkDirection;
    private List<AcademicDegree> academicDegrees;
    private Boolean isInternal;
    private Double masterStudentCount;
    private Double doctoralStudentCount;

    private Instant createdAt;
}
