package vn.iuh.fit.file.dtos.Folder.response;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.file.enums.EntityStatus;
import vn.iuh.fit.file.enums.VisibilityType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FolderDetailsSubResponse {

    private UUID id;
    private String name;
    private UUID parentId;
    private String ownerId;

    private VisibilityType visibility;

    @Builder.Default
    private List<FolderDetailsSubResponse> children = new ArrayList<>();
}
