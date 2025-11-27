package vn.iuh.fit.document_service.dtos.attachment;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentUploadRequest {

    @NotBlank
    private String filename;

    @NotBlank
    private String mimeType;

    @NotBlank
    private String base64Data;
}
