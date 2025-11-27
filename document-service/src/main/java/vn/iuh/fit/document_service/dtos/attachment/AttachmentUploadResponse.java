package vn.iuh.fit.document_service.dtos.attachment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentUploadResponse {

    private UUID id;
    private String filename;
    private String mimeType;
    private Long fileSize;
    private String fileUrl;
}
