package vn.iuh.fit.identity.domain.request;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.identity.constants.AcademicDegree;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReqUpdateDetailsInstructorDTO {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String organization;
    private String position;
    private String thesisWorkDirection;
    private Boolean isInternal;
    private String facultyId;
    private Boolean enabled;
    private List<AcademicDegree> academicDegrees;
}
