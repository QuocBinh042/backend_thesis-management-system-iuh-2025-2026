package vn.iuh.fit.file.dtos.Folder.request;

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
@Getter
@Setter
@Builder
public class FolderCreateRequest {
    private String name;
    private UUID parentId;
    private String ownerId;
}
