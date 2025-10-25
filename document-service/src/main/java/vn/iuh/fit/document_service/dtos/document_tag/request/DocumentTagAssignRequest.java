package vn.iuh.fit.document_service.dtos.document_tag.request;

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
public class DocumentTagAssignRequest {
    private UUID documentId;
    private UUID tagId;
    private UUID appliedBy;
}
