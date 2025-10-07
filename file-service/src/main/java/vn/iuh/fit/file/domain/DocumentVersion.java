package vn.iuh.fit.file.domain;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.file.enums.LifecycleState;
import vn.iuh.fit.file.enums.VirusScanStatus;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table("document_version")
public class DocumentVersion extends AuditableEntity {
    @Id
    private UUID id;
    @Column("document_id")
    private UUID documentId;
    @Column("object_id")
    private UUID objectId;
    @Column("version_no")
    private Integer versionNo;
    @Column("file_name")
    private String fileName;
    @Column("extract_text")
    private String extractText;
    @Column("uploaded_by")
    private UUID uploadedBy;
    @Column("uploaded_at")
    private Instant uploadedAt;
    @Column("mime_type")
    private String mimeType;
    @Column("size_bytes")
    private Long sizeBytes;
    private JsonNode metadata;
    @Column("virus_scan_status")
    private VirusScanStatus virusScanStatus;
    @Column("lifecycle_state")
    private LifecycleState lifecycle;
}
