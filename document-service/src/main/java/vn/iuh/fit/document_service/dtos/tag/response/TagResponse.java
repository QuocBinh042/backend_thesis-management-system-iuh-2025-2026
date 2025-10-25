package vn.iuh.fit.document_service.dtos.tag.response;

import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TagResponse {
    private UUID id;
    private String name;
    private String description;
    private UUID parentId;
    private String parentName;
}
