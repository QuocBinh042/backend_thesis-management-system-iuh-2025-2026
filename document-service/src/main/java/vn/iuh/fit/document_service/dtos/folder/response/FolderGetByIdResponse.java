package vn.iuh.fit.document_service.dtos.folder.response;

import java.time.Instant;
import java.util.List;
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
public class FolderGetByIdResponse {
    private UUID id;
    private String name;
    private UUID parentId;
    private String ownerId;
    private Boolean inheritPermissions;
    private String folderType;
    private Integer docCount;
    private Long totalSizeBytes;
    private Integer itemsCount;
    private String visibility;
    private String type;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;
    private String deletedBy;

    private List<FolderGetByIdResponse> children;

    private List<AncestorDTO> ancestors;

    private String mimeType;
    private Long sizeBytes;
    private String status;
    private String reviewStatus;
    private Boolean isTemplate;

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    @Builder
    public static class AncestorDTO {
        private UUID id;
        private String name;
    }
}
