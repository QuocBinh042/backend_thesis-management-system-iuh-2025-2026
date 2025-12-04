package vn.iuh.fit.document_service.dtos.document_template.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.document_service.enums.CommitteeType;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.TemplateType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentTemplateUpdateRequest {

    private String title;

    private String description;

    private TemplateType templateType;

    private CommitteeType committeeType;

    private DegreeLevel degreeLevel;

    private String fileName;

    private String fileUrl;
}

