package vn.iuh.fit.file.dtos.response;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;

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
public class DocumentTypeCreateResponse {
    private String id;

    private String code;

    private String name;

    private String description;

    private String programId;

    private Instant createdAt;

    private UUID createdBy;

}
