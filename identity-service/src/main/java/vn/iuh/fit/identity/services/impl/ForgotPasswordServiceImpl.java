package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.response.ResForgotPasswordOtpSendDTO;
import vn.iuh.fit.identity.domain.response.ResForgotPasswordOtpVerifyDTO;
import vn.iuh.fit.identity.domain.response.ResResetPasswordDTO;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.ForgotPasswordService;
import vn.iuh.fit.identity.services.grpc.client.NotificationGrpcClientService;
import vn.iuh.grpc.SendForgotPasswordOtpResponse;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class ForgotPasswordServiceImpl implements ForgotPasswordService {

    private static final String OTP_PREFIX = "forgot_password_otp:";
    private static final String RESEND_COOLDOWN_PREFIX = "forgot_password_resend:";
    private static final int OTP_LENGTH = 6;
    private static final long OTP_TTL_SECONDS = 600;
    private static final long RESEND_COOLDOWN_SECONDS = 60;

    private final UserRepository userRepository;
    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;
    private final NotificationGrpcClientService notificationGrpcClientService;
    private final PasswordEncoder passwordEncoder;

    @Value("${application.forgot-password.otp-length:6}")
    private int otpLength;

    @Value("${application.forgot-password.otp-ttl-seconds:600}")
    private long otpTtlSeconds;

    @Value("${application.forgot-password.resend-cooldown-seconds:60}")
    private long resendCooldownSeconds;

    @Override
    public Mono<ResForgotPasswordOtpSendDTO> sendOtp(String email) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        String resendKey = RESEND_COOLDOWN_PREFIX + normalizedEmail;

        return reactiveRedisTemplate.hasKey(resendKey)
                .flatMap(hasCooldown -> {
                    if (Boolean.TRUE.equals(hasCooldown)) {
                        return reactiveRedisTemplate.opsForValue().get(resendKey)
                                .flatMap(remainingSeconds -> {
                                    long remaining = Long.parseLong(remainingSeconds);
                                    throw new ResponseStatusException(
                                            HttpStatus.TOO_MANY_REQUESTS,
                                            "Please wait " + remaining + " seconds before requesting a new OTP"
                                    );
                                });
                    }
                    return Mono.just(false);
                })
                .then(userRepository.findByEmail(normalizedEmail))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Email not found in the system"
                )))
                .flatMap(user -> {
                    String otp = generateOtp();
                    String otpKey = OTP_PREFIX + normalizedEmail;

                    return reactiveRedisTemplate.opsForValue()
                            .set(otpKey, otp, Duration.ofSeconds(OTP_TTL_SECONDS))
                            .flatMap(success -> {
                                if (Boolean.TRUE.equals(success)) {
                                    return reactiveRedisTemplate.opsForValue()
                                            .set(resendKey, String.valueOf(RESEND_COOLDOWN_SECONDS), 
                                                    Duration.ofSeconds(RESEND_COOLDOWN_SECONDS))
                                            .then(sendOtpEmail(normalizedEmail, otp, user.getFullName(), user.getUsername()));
                                }
                                return Mono.error(new ResponseStatusException(
                                        HttpStatus.INTERNAL_SERVER_ERROR,
                                        "Failed to store OTP"
                                ));
                            });
                })
                .map(response -> new ResForgotPasswordOtpSendDTO(
                        response.getSuccess(),
                        response.getMessage(),
                        RESEND_COOLDOWN_SECONDS
                ))
                .onErrorResume(ResponseStatusException.class, e -> {
                    if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                        return reactiveRedisTemplate.opsForValue().get(resendKey)
                                .map(remainingSeconds -> {
                                    long remaining = Long.parseLong(remainingSeconds);
                                    return new ResForgotPasswordOtpSendDTO(
                                            false,
                                            "Please wait " + remaining + " seconds before requesting a new OTP",
                                            remaining
                                    );
                                })
                                .switchIfEmpty(Mono.just(new ResForgotPasswordOtpSendDTO(
                                        false,
                                        e.getReason(),
                                        RESEND_COOLDOWN_SECONDS
                                )));
                    }
                    return Mono.error(e);
                });
    }

    @Override
    public Mono<ResForgotPasswordOtpVerifyDTO> verifyOtp(String email, String otp) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        String otpKey = OTP_PREFIX + normalizedEmail;

        return reactiveRedisTemplate.opsForValue().get(otpKey)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "OTP not found or expired. Please request a new OTP."
                )))
                .flatMap(storedOtp -> {
                    if (storedOtp.equals(otp)) {
                        return reactiveRedisTemplate.delete(otpKey)
                                .then(Mono.just(new ResForgotPasswordOtpVerifyDTO(true, "OTP verified successfully")));
                    } else {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid OTP"
                        ));
                    }
                })
                .onErrorResume(ResponseStatusException.class, e -> 
                        Mono.just(new ResForgotPasswordOtpVerifyDTO(false, e.getReason()))
                );
    }

    @Override
    public Mono<ResResetPasswordDTO> resetPassword(String email, String newPassword) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        String otpKey = OTP_PREFIX + normalizedEmail;

        return reactiveRedisTemplate.hasKey(otpKey)
                .flatMap(hasOtp -> {
                    if (Boolean.FALSE.equals(hasOtp)) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "OTP verification required before resetting password"
                        ));
                    }
                    return userRepository.findByEmail(normalizedEmail);
                })
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Email not found in the system"
                )))
                .flatMap(user -> {
                    String encodedPassword = passwordEncoder.encode(newPassword);
                    user.setPassword(encodedPassword);
                    return userRepository.save(user)
                            .flatMap(savedUser -> reactiveRedisTemplate.delete(otpKey)
                                    .then(Mono.just(new ResResetPasswordDTO(true, "Password reset successfully"))));
                })
                .onErrorResume(ResponseStatusException.class, e -> 
                        Mono.just(new ResResetPasswordDTO(false, e.getReason()))
                );
    }

    private String generateOtp() {
        SecureRandom random = new SecureRandom();
        StringBuilder otp = new StringBuilder(OTP_LENGTH);
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

    private Mono<SendForgotPasswordOtpResponse> sendOtpEmail(String email, String otp, String recipientName, String username) {
        return notificationGrpcClientService.sendForgotPasswordOtp(email, otp, recipientName, username)
                .doOnSuccess(response -> {
                    if (response.getSuccess()) {
                        log.info("Forgot password OTP email sent successfully to: {}", email);
                    } else {
                        log.error("Failed to send forgot password OTP email to: {}, reason: {}", 
                                email, response.getMessage());
                    }
                })
                .doOnError(error -> 
                        log.error("Error sending forgot password OTP email to: {}", email, error)
                );
    }
}

