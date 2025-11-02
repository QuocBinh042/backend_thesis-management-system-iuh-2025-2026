package vn.iuh.fit.document_service.dtos.document_type.response;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.dtos.document.response.DocumentResponse;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class DocumentTypeResponse {
    private String id;

    private String code;

    private String name;

    private String description;

    private String degreeLevel;

    private List<DocumentResponse> documents;

    private Instant createdAt;

    private String createdBy;

    private Instant updatedAt;

    private String updatedBy;

    private Instant deletedAt;

    private String deletedBy;

}
