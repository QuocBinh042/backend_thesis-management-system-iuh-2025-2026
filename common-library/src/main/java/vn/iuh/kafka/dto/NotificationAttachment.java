package vn.iuh.kafka.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Inline attachment content (base64) for notifications/emails.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationAttachment implements Serializable {

    private static final long serialVersionUID = 1L;

    private String filename;
    private String mimeType;
    /**
     * Base64 encoded content.
     */
    private String data;
}
