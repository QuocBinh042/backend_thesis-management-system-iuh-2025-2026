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
public class DocumentTypeDropDownResponse {
    private UUID id;
    private String name;
    private String code;
}
