package vn.iuh.fit.identity.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import vn.iuh.fit.identity.constants.AcademicDegree;
import vn.iuh.fit.identity.domain.Auditable;

import java.util.List;

@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResCommitteeMemberDTO extends Auditable {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private Boolean isInternal;
    private String organization;
    private List<AcademicDegree> degrees;
    private String phoneNumber;
    private Boolean inOtherCommittee;
    private String committeeName;
}
