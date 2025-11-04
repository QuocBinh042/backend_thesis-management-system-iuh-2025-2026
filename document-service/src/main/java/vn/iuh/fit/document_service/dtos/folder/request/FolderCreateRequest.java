package vn.iuh.fit.document_service.dtos.folder.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.enums.FolderType;
import vn.iuh.fit.document_service.enums.VisibilityType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class FolderCreateRequest {
    @NotBlank
    private String name;
    private UUID parentId;
    private String ownerId;
    private FolderType folderType;
    private VisibilityType visibility;
    private Boolean inheritPermissions;
}
