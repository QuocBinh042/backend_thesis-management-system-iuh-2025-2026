package vn.iuh.fit.document_service.dtos.response;

import java.time.LocalDateTime;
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
public class StudentSubmissionDocumentResponse {

    private UUID id;
    private String title;
    private String description;
    private String fileName;
    private String fileUrl;
    private UUID fileId;
    private String createdBy;
    private LocalDateTime createdAt;
}

