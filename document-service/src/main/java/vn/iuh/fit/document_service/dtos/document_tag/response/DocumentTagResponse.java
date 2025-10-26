package vn.iuh.fit.document_service.dtos.document_tag.response;

import java.time.Instant;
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
public class DocumentTagResponse {
    private UUID documentId;
    private UUID tagId;
    private Instant appliedAt;
    private UUID appliedBy;
}