package vn.iuh.fit.document_service.dtos.student_document.request;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.document_service.enums.EntityStatus;
import vn.iuh.fit.document_service.enums.MasterTrack;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDocumentUpdateRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;

    private String description;

    @NotNull(message = "Phải chọn loại tài liệu")
    private UUID categoryId;

    private MasterTrack masterTrack;

    private String fileName;
    private String fileUrl;

    private List<String> cohorts;

    private EntityStatus status;
}

