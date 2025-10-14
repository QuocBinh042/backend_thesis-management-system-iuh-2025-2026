package vn.iuh.fit.file.domain;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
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
@Table(name = "document_version")
public class DocumentVersion extends AuditableEntity {
    @Id
    private UUID id;
    @Column(name = "document_id")
    private UUID documentId;
    @Column(name = "object_id")
    private UUID objectId;
    @Column(name = "version_no")
    private Integer versionNo;
    @Column(name = "file_name")
    private String fileName;
    @Column(name = "extract_text")
    private String extractText;
    @Column(name = "uploaded_by")
    private UUID uploadedBy;
    @Column(name = "uploaded_at")
    private Instant uploadedAt;
    @Column(name = "mime_type")
    private String mimeType;
    @Column(name = "size_bytes")
    private Long sizeBytes;
    private JsonNode metadata;
    @Column(name = "virus_scan_status")
    @Enumerated(EnumType.STRING)
    private VirusScanStatus virusScanStatus;
    @Column(name = "lifecycle_state")
    @Enumerated(EnumType.STRING)
    private LifecycleState lifecycle;
}
