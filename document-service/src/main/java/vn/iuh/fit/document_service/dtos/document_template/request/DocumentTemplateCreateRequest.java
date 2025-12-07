package vn.iuh.fit.document_service.dtos.document_template.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.document_service.enums.CommitteeType;
import vn.iuh.fit.document_service.enums.DegreeLevel;
import vn.iuh.fit.document_service.enums.MasterTrack;
import vn.iuh.fit.document_service.enums.TemplateType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentTemplateCreateRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;

    private String description;

    @NotNull(message = "Loại template không được để trống")
    private TemplateType templateType;

    private CommitteeType committeeType;

    private DegreeLevel degreeLevel;

    private List<String> cohortIds;

    private MasterTrack masterTrack;
}

