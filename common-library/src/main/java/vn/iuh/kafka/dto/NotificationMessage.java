package vn.iuh.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String audienceType;
    private String audienceId;
    private String audienceScope;
    private List<String> scopeIds;
    private String type;
    private String category;
    private String documentType;
    private String title;
    private String content;
    private Map<String, Object> payload;
    private String actionUrl;
    private String createdBy;
    private Boolean isSystem;
    private Instant timestamp;

    private Boolean sendEmail;
    private String emailTemplateCode;
    private String emailSubject;
    private Map<String, Object> emailVariables;
    private List<NotificationAttachment> attachments;
}
