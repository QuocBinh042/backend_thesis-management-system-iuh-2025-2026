package vn.iuh.fit.file.dtos.DocumentType.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DocumentTypeCreateRequest {
    private String code;
    private String name;
    private String description;
    private String programId;
}
