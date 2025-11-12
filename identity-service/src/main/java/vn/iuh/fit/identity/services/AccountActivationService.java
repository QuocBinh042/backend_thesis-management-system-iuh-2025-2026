package vn.iuh.fit.identity.services;

import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.response.ResActivationOtpSendDTO;
import vn.iuh.fit.identity.domain.response.ResActivationOtpVerifyDTO;

/**
 * Định nghĩa các nghiệp vụ kích hoạt tài khoản bằng OTP.
 */
public interface AccountActivationService {
    Mono<ResActivationOtpSendDTO> sendActivationOtp(String identifier);

    Mono<ResActivationOtpVerifyDTO> verifyActivationOtp(String identifier, String otp);
}
