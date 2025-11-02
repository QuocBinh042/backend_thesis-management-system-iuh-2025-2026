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
public class TrashDocumentResponse {
    private UUID id;
    private String title;
    private String ownerId;
    private UUID folderId;
    private Instant updatedAt;
    private Instant deletedAt;
    private String deletedBy;
}
