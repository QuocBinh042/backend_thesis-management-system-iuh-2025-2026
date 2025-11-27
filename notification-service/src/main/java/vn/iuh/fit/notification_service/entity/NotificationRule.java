package vn.iuh.fit.notification_service.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "notification_rules",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_notification_rules_event_type",
            columnNames = {"event_type"}
        )
    },
    indexes = {
        @Index(name = "idx_rules_event_type", columnList = "event_type"),
        @Index(name = "idx_rules_enabled", columnList = "enabled"),
        @Index(name = "idx_rules_template_code", columnList = "template_code")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRule {

    @Id
    @GeneratedValue
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "event_type", nullable = false, length = 100, unique = true)
    private String eventType;

    @Column(name = "template_code", nullable = false, length = 100)
    private String templateCode;

    @Column(name = "send_in_app", nullable = false)
    @Builder.Default
    private Boolean sendInApp = true;

    @Column(name = "send_email", nullable = false)
    @Builder.Default
    private Boolean sendEmail = false;

    @Column(name = "enabled", nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}




