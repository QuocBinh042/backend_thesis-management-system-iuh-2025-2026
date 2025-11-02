package vn.iuh.fit.document_service.dtos.document.resquest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class DocumentRenameRequest {
    @NotBlank(message = "Document name must not be blank")
    @Size(max = 255, message = "Document name must be at most 255 characters")
    private String newName;
}
