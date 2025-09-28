package vn.iuh.fit.identity.domain.request;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonFormat;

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
    @NotBlank(message = "Username is required")
    private String username;
    @NotBlank(message = "Full name is required")
    private String fullName;
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    private String email;
    @NotBlank(message = "Organization is required")
    private String organization;
    private List<AcademicDegree> degrees;
    private String facultyId;
    @NotBlank(message = "Faculty name is required")
    private String phoneNumber;
    private Boolean isInternal;
    @NotBlank(message = "Position is required")
    private String position;
}
