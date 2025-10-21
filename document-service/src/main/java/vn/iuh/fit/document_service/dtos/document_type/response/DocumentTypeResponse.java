package vn.iuh.fit.document_service.dtos.document_type.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.entity.Document;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DocumentTypeResponse {
    private UUID id;

    private String code;

    private String name;

    private String description;

    private String programId;

    private List<Document> documents;

    private Instant createdAt;

    private UUID createdBy;

    private Instant updatedAt;

    private UUID updatedBy;

    private Instant deletedAt;

    private UUID deletedBy;

}
