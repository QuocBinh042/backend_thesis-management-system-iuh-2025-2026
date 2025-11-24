package vn.iuh.kafka.dto;

import java.io.Serializable;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for welcome email notification via Kafka.
 * 
 * @author IUH Software Development Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WelcomeEmailMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String email;
    private String recipientName;
    private String username;
    private String facultyName;
    private String facultyCode;
    private String cohortName;
    private String majorName;
    private String majorCode;
    private String className;
    private String classCode;
    private Instant timestamp;
    
    /**
     * Converts this message to EmailNotificationMessage format for the consumer.
     */
    public EmailNotificationMessage toEmailNotificationMessage() {
        Map<String, Object> variables = new HashMap<>();
        if (recipientName != null && !recipientName.isEmpty()) {
            variables.put("recipientName", recipientName);
        }
        if (username != null && !username.isEmpty()) {
            variables.put("username", username);
        }
        if (facultyName != null && !facultyName.isEmpty()) {
            variables.put("facultyName", facultyName);
        }
        if (facultyCode != null && !facultyCode.isEmpty()) {
            variables.put("facultyCode", facultyCode);
        }
        if (cohortName != null && !cohortName.isEmpty()) {
            variables.put("cohortName", cohortName);
        }
        if (majorName != null && !majorName.isEmpty()) {
            variables.put("majorName", majorName);
        }
        if (majorCode != null && !majorCode.isEmpty()) {
            variables.put("majorCode", majorCode);
        }
        if (className != null && !className.isEmpty()) {
            variables.put("className", className);
        }
        if (classCode != null && !classCode.isEmpty()) {
            variables.put("classCode", classCode);
        }
        
        return EmailNotificationMessage.builder()
                .to(email)
                .subject("Chào mừng đến với Hệ thống Quản lý Khóa luận Tốt nghiệp - IPE IUH")
                .body(null) // Will use template
                .senderAlias("NOREPLY")
                .variables(variables)
                .timestamp(timestamp != null ? timestamp : Instant.now())
                .isHtml(true)
                .build();
    }
}



