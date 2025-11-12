package vn.iuh.fit.identity.domain.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload xác thực OTP kích hoạt tài khoản.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReqVerifyActivationOtpDTO {
    @NotBlank(message = "identifier không được để trống")
    @Size(max = 128, message = "identifier tối đa 128 ký tự")
    private String identifier;

    @NotBlank(message = "OTP không được để trống")
    @Pattern(regexp = "^[0-9]{6}$", message = "OTP phải gồm 6 chữ số")
    private String otp;
}
