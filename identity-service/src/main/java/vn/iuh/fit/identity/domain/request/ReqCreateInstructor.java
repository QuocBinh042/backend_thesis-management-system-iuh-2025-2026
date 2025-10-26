package vn.iuh.fit.identity.domain.request;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class ReqCreateInstructor {
    private String username;
    @NotBlank(message = "Full name is required")
    private String fullName;
    @Email(message = "Email should be valid")
    private String email;
    @NotBlank(message = "Organization is required")
    private String organization;
    private List<AcademicDegree> degrees;
    private String facultyId;
    private String phoneNumber;
    private Boolean isInternal;
    private String position;
    private String thesisWorkDirection;
    private Boolean isCommitteeMember;
}
