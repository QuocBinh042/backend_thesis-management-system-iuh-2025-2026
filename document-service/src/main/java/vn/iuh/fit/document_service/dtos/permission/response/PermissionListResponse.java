package vn.iuh.fit.document_service.dtos.permission.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionListResponse {
    private PermissionEntityContext entity;
    private PermissionPrincipalResponse owner;
    private List<PermissionResponse> direct;
    private List<PermissionResponse> inherited;
    private PermissionResponse linkSharing;
}

