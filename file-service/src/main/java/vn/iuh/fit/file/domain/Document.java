package vn.iuh.fit.file.domain;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.annotation.Id;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.persistence.Column;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.file.enums.ReviewStatus;
import vn.iuh.fit.file.enums.VisibilityType;

@Table(name = "documents")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Document extends AuditableEntity {
    @Id
    private UUID id;
    @Column(name = "external_id")
    private String externalId;
    private String title;
    private String description;
    @Column(name = "owner_id")
    private UUID ownerId;
    @Column(name = "current_version_id")
    private UUID currentVersionId;
    private JsonNode tags;
    @Column(name = "folder_id")
    private UUID folderId;
    @Column(name = "faculty_code")
    private String facultyCode;
    private VisibilityType visibility;
    @Column(name = "review_status")
    @Builder.Default
    private ReviewStatus reviewStatus = ReviewStatus.SUBMITTED;
    @Column(name = "is_template")
    @Builder.Default
    private boolean isTemplate = false;
    @Column(name = "retention_until")
    private Instant retentionUntil;
}
