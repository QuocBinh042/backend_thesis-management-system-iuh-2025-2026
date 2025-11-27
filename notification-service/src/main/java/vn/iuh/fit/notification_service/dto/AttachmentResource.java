package vn.iuh.fit.notification_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Inline/attached resource represented as base64 content.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentResource {

    @NotBlank
    private String filename;

    @NotBlank
    private String mimeType;

    @NotBlank
    private String base64Data;
}
