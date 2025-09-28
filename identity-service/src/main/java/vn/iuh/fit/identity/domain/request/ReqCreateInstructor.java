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
    private String username;
    private String fullName;
    private String email;
    private String organization;
    private List<AcademicDegree> degrees;
    private String facultyId;
    private String phoneNumber;
    private Boolean isInternal;
    private String position;
}
