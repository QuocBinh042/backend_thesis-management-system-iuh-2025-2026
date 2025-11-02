package vn.iuh.fit.document_service.dtos.trash;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class TrashFolderResponse {
    private UUID id;
    private String name;
    private UUID parentId;
    private String ownerId;
    private Instant updatedAt;
    private Instant deletedAt;
    private String deletedBy;
}
