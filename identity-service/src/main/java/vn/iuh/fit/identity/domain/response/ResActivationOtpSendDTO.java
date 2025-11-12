package vn.iuh.fit.identity.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Thông tin phản hồi khi yêu cầu gửi OTP.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResActivationOtpSendDTO {
    private String identifier;
    private boolean reusedExistingOtp;
    private long expiresInSeconds;
    private String message;
}
