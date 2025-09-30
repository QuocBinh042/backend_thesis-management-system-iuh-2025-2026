package vn.iuh.fit.identity.domain.request;

import java.util.List;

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
public class ReqSaveLecturesDTO {
    private String username;
    private String fullName;
    private String email;
    private String facultyId;
    private String organization;
    private String position;
    private String phoneNumber;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private List<AcademicDegree> degrees;
    private Boolean isInternal;
}