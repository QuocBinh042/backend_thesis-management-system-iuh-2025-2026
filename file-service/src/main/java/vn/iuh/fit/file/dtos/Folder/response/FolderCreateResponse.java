package vn.iuh.fit.file.dtos.Folder.response;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.file.enums.VisibilityType;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class FolderCreateResponse {
    private UUID id;
    private String name;
    private UUID parentId;
    private String ownerId;
    private VisibilityType visibility;
    private Instant createdAt;
    private UUID createdBy;
}
