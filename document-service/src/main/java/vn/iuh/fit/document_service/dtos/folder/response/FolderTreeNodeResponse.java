package vn.iuh.fit.document_service.dtos.folder.response;

import java.util.UUID;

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
public class FolderTreeNodeResponse {
    private UUID id;
    private String name;
    private UUID parentId;
    private Boolean hasChildren;
}

