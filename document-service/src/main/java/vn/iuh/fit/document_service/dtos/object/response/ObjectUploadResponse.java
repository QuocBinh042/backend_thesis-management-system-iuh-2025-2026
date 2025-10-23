package vn.iuh.fit.document_service.dtos.object.response;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ObjectUploadResponse {
    private UUID id;

    private String minioBucket;

    private String minioObjectKey;

    private String objectHash;

    private Long sizeBytes;

    private Integer refCount;
}
