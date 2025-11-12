package vn.iuh.fit.document_service.dtos.permission.response;

import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.enums.EntityType;
import vn.iuh.fit.document_service.enums.VisibilityType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionEntityContext {
    private UUID id;
    private EntityType type;
    private String name;
    private VisibilityType visibility;
    private boolean inheritPermissions;
    private List<PermissionBreadcrumb> breadcrumbs;
}

