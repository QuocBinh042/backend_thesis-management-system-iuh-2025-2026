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
import vn.iuh.fit.file.enums.ReviewStatus;
import vn.iuh.fit.file.enums.VisibilityType;

@Table("documents")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Document extends AuditableEntity {
    @Id
    private UUID id;
    @Column("external_id")
    private String externalId;
    private String title;
    private String description;
    @Column("owner_id")
    private UUID ownerId;
    @Column("current_version_id")
    private UUID currentVersionId;
    private JsonNode tags;
    @Column("folder_id")
    private UUID folderId;
    @Column("faculty_code")
    private String facultyCode;
    private VisibilityType visibility;
    @Column("review_status")
    @Builder.Default
    private ReviewStatus reviewStatus = ReviewStatus.SUBMITTED;
    @Column("is_template")
    @Builder.Default
    private boolean isTemplate = false;
    @Column("retention_until")
    private Instant retentionUntil;
}
