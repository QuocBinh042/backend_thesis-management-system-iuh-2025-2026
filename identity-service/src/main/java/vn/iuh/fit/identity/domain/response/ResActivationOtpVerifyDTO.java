package vn.iuh.fit.identity.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Thông tin phản hồi sau khi kích hoạt thành công.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResActivationOtpVerifyDTO {
    private String userId;
    private String username;
    private String email;
    private boolean enabled;
    private String message;
}
