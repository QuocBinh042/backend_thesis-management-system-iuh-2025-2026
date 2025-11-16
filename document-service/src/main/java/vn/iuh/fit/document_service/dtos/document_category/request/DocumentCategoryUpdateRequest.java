package vn.iuh.fit.document_service.dtos.document_category.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
public class DocumentCategoryUpdateRequest {

    @NotBlank(message = "Tên loại tài liệu không được để trống")
    private String name;

    private String description;

    @NotNull(message = "Phải chọn cấp độ (Thạc sĩ hoặc Tiến sĩ)")
    private String degreeLevel;

    @NotEmpty(message = "Phải chọn ít nhất một vai trò")
    private List<String> roles;
}

