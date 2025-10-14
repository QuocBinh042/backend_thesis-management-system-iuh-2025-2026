package vn.iuh.fit.file.domain;

import java.util.UUID;

import org.springframework.data.annotation.Id;

import jakarta.persistence.Column;
import jakarta.persistence.Table;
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
@Table(name = "objects")
public class Object extends AuditableEntity {
    @Id
    private UUID id;
    @Column(name = "minio_bucket")
    private String minioBucket;
    @Column(name = "minio_object_key")
    private String minioObjectKey;
    @Column(name = "object_hash")
    private String objectHash;
    @Column(name = "size_bytes")
    private Long sizeBytes;
    @Column(name = "ref_count")
    private Integer refCount;
}
