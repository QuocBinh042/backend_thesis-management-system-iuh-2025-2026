package vn.iuh.fit.document_service.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.document_service.enums.TemplateType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentTemplateUpdateRequest {

    private String title;

    private String description;

    private TemplateType templateType;

    private Boolean status;
}

