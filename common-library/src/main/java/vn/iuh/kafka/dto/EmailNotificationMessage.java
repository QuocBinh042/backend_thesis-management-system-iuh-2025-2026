package vn.iuh.kafka.dto;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailNotificationMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String to;
    private String subject;
    private String body;
    private String senderAlias;
    private Map<String, Object> variables;
    private Instant timestamp;
    
    @Builder.Default
    private Boolean isHtml = false;

    private List<NotificationAttachment> attachments;
}



