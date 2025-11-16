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

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDocumentCreateRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;

    private String description;

    @NotNull(message = "Phải chọn loại tài liệu")
    private UUID categoryId;

    @NotBlank(message = "Phải chọn cấp độ (Thạc sĩ hoặc Tiến sĩ)")
    private String degreeLevel;

    private String fileName;
    private String fileUrl;

    private List<String> cohorts;
}

