package vn.iuh.fit.document_service.dtos.document.resquest;

import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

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
public class DocumentCreateRequest {
    private String title;
    private String description;
    private String ownerId;
    private UUID documentTypeId;
    private UUID folderId;
    private MultipartFile file;
    private Boolean isTemplate;
}
