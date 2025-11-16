package vn.iuh.fit.document_service.dtos.document_category.response;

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
public class DocumentCategoryResponse {

    private UUID id;
    private String name;
    private String description;
    private String degreeLevel;
    private List<String> roles;
    private String status;
    private Instant createdAt;
}

