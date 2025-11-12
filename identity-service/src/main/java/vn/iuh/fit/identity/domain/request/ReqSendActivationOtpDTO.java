package vn.iuh.fit.identity.domain.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload yêu cầu gửi OTP kích hoạt tài khoản.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReqSendActivationOtpDTO {
    /**
     * Có thể là username hoặc email. Tự động nhận diện theo định dạng.
     */
    @NotBlank(message = "identifier không được để trống")
    @Size(max = 128, message = "identifier tối đa 128 ký tự")
    private String identifier;
}
