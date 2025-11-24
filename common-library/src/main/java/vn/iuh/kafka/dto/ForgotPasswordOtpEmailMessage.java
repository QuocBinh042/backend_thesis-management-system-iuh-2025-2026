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
 * DTO for forgot password OTP email notification via Kafka.
 * 
 * @author IUH Software Development Team
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForgotPasswordOtpEmailMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String email;
    private String otp;
    private String recipientName;
    private String username;
    private Instant timestamp;
    
    /**
     * Converts this message to EmailNotificationMessage format for the consumer.
     */
    public EmailNotificationMessage toEmailNotificationMessage() {
        Map<String, Object> variables = new HashMap<>();
        variables.put("otp", otp);
        if (recipientName != null && !recipientName.isEmpty()) {
            variables.put("recipientName", recipientName);
        }
        if (username != null && !username.isEmpty()) {
            variables.put("username", username);
        }
        
        return EmailNotificationMessage.builder()
                .to(email)
                .subject("Mã xác thực khôi phục mật khẩu - IPE IUH")
                .body(null) // Will use template
                .senderAlias("NOREPLY")
                .variables(variables)
                .timestamp(timestamp != null ? timestamp : Instant.now())
                .isHtml(true)
                .build();
    }
}



