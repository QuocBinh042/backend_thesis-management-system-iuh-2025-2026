package vn.iuh.fit.document_service.dtos.permission.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.enums.PrincipalType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionPrincipalResponse {
    private PrincipalType type;
    private String id;
    private String displayName;
    private String email;
    private String avatarUrl;
    private String organization;
    private String roleName;
    private boolean active;
}

