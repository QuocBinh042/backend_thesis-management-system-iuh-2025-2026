package vn.iuh.fit.notification_service.entity;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.DocumentType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;
import vn.iuh.fit.notification_service.enums.DegreeLevel;
import vn.iuh.fit.notification_service.enums.MasterTrack;

@Entity
@Table(
    name = "notifications",
    indexes = {
        @Index(
            name = "idx_notifications_audience",
            columnList = "audience_type, audience_id, created_at"
        ),
        @Index(
            name = "idx_notifications_doc_type",
            columnList = "category, document_type, created_at"
        ),
        @Index(name = "idx_notifications_type", columnList = "type"),
        @Index(name = "idx_notifications_category", columnList = "category"),
        @Index(name = "idx_notifications_created_at", columnList = "created_at"),
        @Index(name = "idx_notifications_read_at", columnList = "read_at"),
        @Index(name = "idx_notifications_is_system", columnList = "is_system"),
        @Index(name = "idx_notifications_degree_level", columnList = "degree_level"),
        @Index(name = "idx_notifications_master_track", columnList = "master_track")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "audience_type", nullable = false, length = 30)
    @Builder.Default
    private AudienceType audienceType = AudienceType.USER;

    @Column(name = "audience_id", length = 36)
    private String audienceId;

    @Column(name = "type", nullable = false, length = 100)
    private String type;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private NotificationCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", length = 50)
    private DocumentType documentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "degree_level", length = 20)
    private DegreeLevel degreeLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "master_track", length = 20)
    private MasterTrack masterTrack;

    @Column(name = "title", nullable = false, columnDefinition = "TEXT")
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @Column(name = "action_url", columnDefinition = "TEXT")
    private String actionUrl;

    @Column(name = "created_by", length = 36)
    private String createdBy;

    @Column(name = "is_system", nullable = false)
    @Builder.Default
    private Boolean isSystem = false;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    public boolean isRead() {
        return this.readAt != null;
    }

    public void markAsRead() {
        if (this.readAt == null) {
            this.readAt = Instant.now();
        }
    }
}
