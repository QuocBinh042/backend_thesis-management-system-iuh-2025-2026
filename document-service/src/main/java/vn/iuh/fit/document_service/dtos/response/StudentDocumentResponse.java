package vn.iuh.fit.document_service.dtos.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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
public class StudentDocumentResponse {

    private UUID id;

    private String title;

    private String description;

    private TemplateType templateType;

    private String fileName;

    private String fileUrl;

    private LocalDateTime createdAt;

    private Boolean status;

    private DegreeLevel degreeLevel;

    private List<String> cohortIds;

    private MasterTrack masterTrack;
}

