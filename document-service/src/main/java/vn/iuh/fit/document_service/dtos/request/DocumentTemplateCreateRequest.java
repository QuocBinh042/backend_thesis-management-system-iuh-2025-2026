package vn.iuh.fit.document_service.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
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

    private Boolean status;
}

