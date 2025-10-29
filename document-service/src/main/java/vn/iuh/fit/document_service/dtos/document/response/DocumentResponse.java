package vn.iuh.fit.document_service.dtos.document.response;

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
public class DocumentResponse {
    private UUID id;

    private String externalId;

    private String title;

    private String description;

    private String ownerId;
}
