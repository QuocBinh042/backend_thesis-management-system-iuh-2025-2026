package vn.iuh.fit.notification_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationCreateRequest {

    @NotNull(message = "Audience type is required")
    private AudienceType audienceType;

    private String audienceId;

    @NotBlank(message = "Type is required")
    private String type;

    @NotNull(message = "Category is required")
    private NotificationCategory category;

    private String documentType;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Content is required")
    private String content;

    private Map<String, Object> payload;

    private String actionUrl;

    private String createdBy;

    @Builder.Default
    private Boolean isSystem = false;

    private String degreeLevel;

    private String masterTrack;

    private List<AttachmentResource> attachments;
}
