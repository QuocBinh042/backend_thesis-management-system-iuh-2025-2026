package vn.iuh.fit.document_service.dtos.folder.response;

import java.util.List;
import java.util.UUID;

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
public class FolderCreateResponse {
    private UUID id;
    private String name;

    private UUID parentId;

    private List<FolderChildResponse> children;

    private String ownerId;
    private Boolean inheritPermissions;
    private FolderType folderType;
    private Integer docCount;
    private Long size;
    private VisibilityType visibility;

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    @Builder
    public static class FolderChildResponse {
        private UUID id;
        private String name;
    }
}
