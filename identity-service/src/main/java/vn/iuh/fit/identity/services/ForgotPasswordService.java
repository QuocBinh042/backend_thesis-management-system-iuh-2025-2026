package vn.iuh.fit.identity.services;

import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.response.ResForgotPasswordOtpSendDTO;
import vn.iuh.fit.identity.domain.response.ResForgotPasswordOtpVerifyDTO;
import vn.iuh.fit.identity.domain.response.ResResetPasswordDTO;

public interface ForgotPasswordService {
    Mono<ResForgotPasswordOtpSendDTO> sendOtp(String email);
    Mono<ResForgotPasswordOtpVerifyDTO> verifyOtp(String email, String otp);
    Mono<ResResetPasswordDTO> resetPassword(String email, String newPassword);
    Mono<ResForgotPasswordOtpSendDTO> getResendCooldown(String email);
    Mono<ResForgotPasswordOtpVerifyDTO> checkVerifiedStatus(String email);
}

