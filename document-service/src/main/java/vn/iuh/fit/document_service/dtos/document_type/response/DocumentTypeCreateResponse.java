package vn.iuh.fit.document_service.dtos.document_type.response;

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
public class DocumentTypeCreateResponse {
    private UUID id;

    private String code;

    private String name;

    private String description;

    private String programId;

}
