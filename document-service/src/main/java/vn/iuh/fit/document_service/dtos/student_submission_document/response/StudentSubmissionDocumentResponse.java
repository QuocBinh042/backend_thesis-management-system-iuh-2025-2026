package vn.iuh.fit.document_service.dtos.student_submission_document.response;

import java.time.Instant;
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
    private String fileName;
    private String fileUrl;
    private UUID fileId;
    private String studentId;
    private String status;
    private Instant createdAt;
}

