package vn.iuh.fit.document_service.dtos.permission.response;

import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.enums.EntityType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionBreadcrumb {
    private UUID id;
    private String name;
    private EntityType type;
}

