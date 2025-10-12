package vn.iuh.fit.document_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "objects", uniqueConstraints = @UniqueConstraint(columnNames = {"object_hash"}))
public class Object extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "minio_bucket", nullable = false)
    private String minioBucket;

    @Column(name = "minio_object_key", nullable = false)
    private String minioObjectKey;

    @Column(name = "object_hash", nullable = false)
    private String objectHash;

    @Column(name = "size_bytes", nullable = false)
    private Long sizeBytes;

    @Column(name = "ref_count")
    private Integer refCount = 0;

    @OneToMany(mappedBy = "object", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<DocumentVersion> documentVersions;
}
