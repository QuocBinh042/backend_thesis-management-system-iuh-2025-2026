package vn.iuh.fit.document_service.dtos.response;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.document_service.enums.TemplateType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentTemplateResponse {

    private UUID id;

    private String title;

    private String description;

    private TemplateType templateType;

    private String fileName;

    private String fileUrl;

    private LocalDateTime createdAt;

    private Boolean status;
}

