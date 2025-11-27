package vn.iuh.fit.document_service.dtos.attachment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Base64;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentUploadRequest {

    @NotBlank
    private String filename;

    @NotBlank
    private String mimeType;

    @NotNull
    @JsonIgnore
    private byte[] data;

    @JsonProperty("base64Data")
    public String getBase64Data() {
        return data != null && data.length > 0
                ? Base64.getEncoder().encodeToString(data)
                : null;
    }

    @JsonProperty("base64Data")
    public void setBase64Data(String base64Data) {
        this.data = base64Data != null ? Base64.getDecoder().decode(base64Data) : null;
    }
}
