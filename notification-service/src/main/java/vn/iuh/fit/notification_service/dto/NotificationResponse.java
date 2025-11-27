package vn.iuh.fit.notification_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    
    private UUID id;
    private AudienceType audienceType;
    private String audienceId;
    private String type;
    private NotificationCategory category;
    private String documentType;
    private String title;
    private String content;
    private Map<String, Object> payload;
    private String actionUrl;
    private String createdBy;
    private Boolean isSystem;
    private Instant readAt;
    private Instant createdAt;
    private Boolean isRead;
}

