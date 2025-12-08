package vn.iuh.fit.notification_service.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.iuh.fit.notification_service.enums.AudienceScope;
import vn.iuh.fit.notification_service.enums.AudienceType;
import vn.iuh.fit.notification_service.enums.NotificationCategory;
import vn.iuh.fit.notification_service.model.MailTemplateCode;
import vn.iuh.fit.notification_service.json.AudienceScopeDeserializer;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDispatchRequest {

    @NotNull
    @JsonDeserialize(using = AudienceScopeDeserializer.class)
    private AudienceScope audienceScope;

    private List<String> scopeIds;

    private String targetAudienceType; // FACULTY, ALL_FACULTIES, ALL_STUDENTS, USER, GLOBAL

    @NotBlank
    private String type;

    @NotNull
    private NotificationCategory category;

    private String documentType;

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    private Map<String, Object> payload;

    private String actionUrl;

    private String createdBy;

    private boolean isSystem;

    private boolean sendEmail;

    private String emailSubject;

    private MailTemplateCode emailTemplate;

    private Map<String, Object> emailVariables;

    private List<AttachmentResource> attachments;

    private String degreeLevel;

    private String masterTrack;

    public AudienceScope resolveAudienceScope() {
        return this.audienceScope != null ? this.audienceScope : AudienceScope.USER_LIST;
    }
}
