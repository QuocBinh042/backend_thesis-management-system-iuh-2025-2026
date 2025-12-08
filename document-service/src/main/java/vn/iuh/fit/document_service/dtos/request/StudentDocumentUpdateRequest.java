package vn.iuh.fit.document_service.dtos.request;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.MasterTrack;
import vn.iuh.fit.document_service.enums.TemplateType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDocumentUpdateRequest {

    private String title;

    private String description;

    private TemplateType templateType;

    private DegreeLevel degreeLevel;

    private List<String> cohortIds;

    private MasterTrack masterTrack;

    private Boolean status;
}

