package vn.iuh.fit.document_service.dtos.tag.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TagUpdateRequest {
    @NotBlank(message = "Tag name is required")
    @Size(max = 100, message = "Tag name must be less than 100 characters")
    private String name;

    @Size(max = 255, message = "Description must be less than 255 characters")
    private String description;

    private UUID parentId;
}
