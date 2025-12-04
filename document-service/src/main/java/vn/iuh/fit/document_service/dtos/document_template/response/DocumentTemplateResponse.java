package vn.iuh.fit.document_service.dtos.document_template.response;

import java.time.Instant;
import java.util.UUID;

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
public class DocumentTemplateResponse {

    private UUID id;

    private String title;

    private String description;

    private TemplateType templateType;

    private CommitteeType committeeType;

    private DegreeLevel degreeLevel;

    private String fileName;

    private String fileUrl;

    private Long fileSize;

    private String contentType;

    private String status;

    private Instant createdAt;

    private Instant updatedAt;
}

