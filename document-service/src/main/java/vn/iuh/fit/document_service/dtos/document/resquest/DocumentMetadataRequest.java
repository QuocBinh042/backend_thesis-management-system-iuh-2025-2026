package vn.iuh.fit.document_service.dtos.document.resquest;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DocumentMetadataRequest {
    private String title;
    private String description;
    private String ownerId;
    private UUID documentTypeId;
    private UUID folderId;
    private Boolean isTemplate;
}