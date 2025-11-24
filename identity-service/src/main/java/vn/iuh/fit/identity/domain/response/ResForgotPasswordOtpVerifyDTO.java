package vn.iuh.fit.identity.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResForgotPasswordOtpVerifyDTO {
    private boolean success;
    private String message;
}






