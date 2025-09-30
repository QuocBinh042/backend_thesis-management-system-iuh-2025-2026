package vn.iuh.fit.identity.domain.response;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.identity.constants.AcademicDegree;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ResAssignInstructorRoleToLecturerDTO {
    @Id
    private String id;
    private String username;
    private String fullName;
    private String email;
    private String facultyId;
    private Set<String> roles;

    // supervisor
    private String organization;
    private String position;
    private List<AcademicDegree> degrees;
    private String phoneNumber;
    private Boolean isInternal;
    private Boolean isApproved;
    private Double masterStudentCount;
    private Double doctoralStudentCount;
    private Boolean isCommitteeMember;
}
