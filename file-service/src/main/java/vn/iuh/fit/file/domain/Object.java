package vn.iuh.fit.file.domain;

import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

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
@Table("objects")
public class Object extends AuditableEntity {
    @Id
    private UUID id;
    @Column("minio_bucket")
    private String minioBucket;
    @Column("minio_object_key")
    private String minioObjectKey;
    @Column("object_hash")
    private String objectHash;
    @Column("size_bytes")
    private Long sizeBytes;
    @Column("ref_count")
    private Integer refCount;
}
