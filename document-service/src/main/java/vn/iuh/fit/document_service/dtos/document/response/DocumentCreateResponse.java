package vn.iuh.fit.document_service.dtos.document.response;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.enums.VisibilityType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DocumentCreateResponse {
    private UUID id;
    private String externalId;
    private String title;
    private String description;
    private String ownerId;
    private FolderResponse folder;
    private String documentTypeName;
    private Integer versionNo;
    private String fileName;
    private String mimeType;
    private Long sizeBytes;
    private Instant uploadedAt;
    private VisibilityType visibility;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FolderResponse {
        private UUID id;
        private String name;
        private String ownerId;
        private VisibilityType visibility;
    }
}
