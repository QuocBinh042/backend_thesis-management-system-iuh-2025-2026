package vn.iuh.fit.document_service.dtos.student_document.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDocumentResponse {

    private UUID id;
    private String title;
    private String description;
    private UUID categoryId;
    private String categoryName;
    private String degreeLevel;
    private List<String> roles;
    private List<String> cohorts;
    private String status;
    private String fileName;
    private String fileUrl;
    private UUID fileId;
    private Instant createdAt;
}

