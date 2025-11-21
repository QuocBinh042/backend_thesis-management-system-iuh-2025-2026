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
import vn.iuh.fit.identity.services.kafka.ReactiveKafkaProducerService;
import vn.iuh.kafka.dto.ForgotPasswordOtpEmailMessage;
import vn.iuh.kafka.topics.KafkaTopics;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class ForgotPasswordServiceImpl implements ForgotPasswordService {

    private static final String OTP_PREFIX = "forgot_password_otp:";
    private static final String RESEND_COOLDOWN_PREFIX = "forgot_password_resend:";
    private static final String VERIFIED_PREFIX = "forgot_password_verified:";
    private static final int OTP_LENGTH = 6;
    private static final long OTP_TTL_SECONDS = 600;
    private static final long RESEND_COOLDOWN_SECONDS = 60;
    private static final long VERIFIED_TTL_SECONDS = 600;

    private final UserRepository userRepository;
    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;
    private final ReactiveKafkaProducerService kafkaProducer;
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

        return getRemainingCooldownSeconds(normalizedEmail)
                .flatMap(remaining -> {
                    if (remaining > 0) {
                        return Mono.just(new ResForgotPasswordOtpSendDTO(
                                false,
                                "Please wait " + remaining + " seconds before requesting a new OTP",
                                remaining
                        ));
                    }
                    return userRepository.findByEmail(normalizedEmail)
                            .switchIfEmpty(Mono.error(new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Email not found in the system"
                            )))
                            .flatMap(user -> {
                                String otp = generateOtp();
                                String otpKey = OTP_PREFIX + normalizedEmail;
                                long currentTimestamp = System.currentTimeMillis() / 1000;

                                return reactiveRedisTemplate.opsForValue()
                                        .set(otpKey, otp, Duration.ofSeconds(OTP_TTL_SECONDS))
                                        .flatMap(success -> {
                                            if (Boolean.TRUE.equals(success)) {
                                                return reactiveRedisTemplate.opsForValue()
                                                        .set(resendKey, String.valueOf(currentTimestamp), 
                                                                Duration.ofSeconds(RESEND_COOLDOWN_SECONDS))
                                                        .then(sendOtpEmail(normalizedEmail, otp, user.getFullName(), user.getUsername()))
                                                        .then(Mono.just(new ResForgotPasswordOtpSendDTO(
                                                                true,
                                                                "OTP email sent successfully",
                                                                RESEND_COOLDOWN_SECONDS
                                                        )));
                                            }
                                            return Mono.error(new ResponseStatusException(
                                                    HttpStatus.INTERNAL_SERVER_ERROR,
                                                    "Failed to store OTP"
                                            ));
                                        });
                            });
                })
                .onErrorResume(ResponseStatusException.class, e -> {
                    if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                        return getRemainingCooldownSeconds(normalizedEmail)
                                .map(remaining -> new ResForgotPasswordOtpSendDTO(
                                        false,
                                        e.getReason(),
                                        remaining
                                ));
                    }
                    return Mono.error(e);
                });
    }

    @Override
    public Mono<ResForgotPasswordOtpVerifyDTO> verifyOtp(String email, String otp) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        String otpKey = OTP_PREFIX + normalizedEmail;
        String verifiedKey = VERIFIED_PREFIX + normalizedEmail;

        return reactiveRedisTemplate.opsForValue().get(otpKey)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "OTP not found or expired. Please request a new OTP."
                )))
                .flatMap(storedOtp -> {
                    if (storedOtp.equals(otp)) {
                        return reactiveRedisTemplate.opsForValue()
                                .set(verifiedKey, "1", Duration.ofSeconds(VERIFIED_TTL_SECONDS))
                                .flatMap(success -> {
                                    if (Boolean.TRUE.equals(success)) {
                                        return reactiveRedisTemplate.delete(otpKey)
                                                .then(Mono.just(new ResForgotPasswordOtpVerifyDTO(true, "OTP verified successfully")));
                                    }
                                    return Mono.error(new ResponseStatusException(
                                            HttpStatus.INTERNAL_SERVER_ERROR,
                                            "Failed to mark OTP as verified"
                                    ));
                                });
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
        String verifiedKey = VERIFIED_PREFIX + normalizedEmail;
        String otpKey = OTP_PREFIX + normalizedEmail;
        String resendKey = RESEND_COOLDOWN_PREFIX + normalizedEmail;

        return reactiveRedisTemplate.hasKey(verifiedKey)
                .flatMap(hasVerified -> {
                    if (Boolean.FALSE.equals(hasVerified)) {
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
                            .flatMap(savedUser -> 
                                    reactiveRedisTemplate.delete(verifiedKey)
                                            .then(reactiveRedisTemplate.delete(otpKey))
                                            .then(reactiveRedisTemplate.delete(resendKey))
                                            .then(Mono.just(new ResResetPasswordDTO(true, "Password reset successfully")))
                            );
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

    private Mono<Void> sendOtpEmail(String email, String otp, String recipientName, String username) {
        ForgotPasswordOtpEmailMessage message = ForgotPasswordOtpEmailMessage.builder()
                .email(email)
                .otp(otp)
                .recipientName(recipientName)
                .username(username)
                .timestamp(java.time.Instant.now())
                .build();
        
        return kafkaProducer.send(KafkaTopics.EMAIL_FORGOT_PASSWORD_OTP, email, message)
                .doOnSuccess(result -> 
                        log.info("Forgot password OTP email notification sent to Kafka successfully - to: {}", email)
                )
                .doOnError(error -> 
                        log.error("Error sending forgot password OTP email notification to Kafka - to: {}", email, error)
                );
    }

    private Mono<Long> getRemainingCooldownSeconds(String email) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        String resendKey = RESEND_COOLDOWN_PREFIX + normalizedEmail;

        return reactiveRedisTemplate.hasKey(resendKey)
                .flatMap(hasKey -> {
                    if (Boolean.TRUE.equals(hasKey)) {
                        return reactiveRedisTemplate.opsForValue().get(resendKey)
                                .map(timestampStr -> {
                                    try {
                                        long timestamp = Long.parseLong(timestampStr);
                                        long currentTime = System.currentTimeMillis() / 1000;
                                        long elapsed = currentTime - timestamp;
                                        long remaining = RESEND_COOLDOWN_SECONDS - elapsed;
                                        return Math.max(0, remaining);
                                    } catch (NumberFormatException e) {
                                        return 0L;
                                    }
                                })
                                .switchIfEmpty(Mono.just(0L));
                    }
                    return Mono.just(0L);
                });
    }

    @Override
    public Mono<ResForgotPasswordOtpSendDTO> getResendCooldown(String email) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        return getRemainingCooldownSeconds(normalizedEmail)
                .map(remaining -> new ResForgotPasswordOtpSendDTO(
                        remaining > 0,
                        remaining > 0 ? "Please wait " + remaining + " seconds before requesting a new OTP" : "You can request a new OTP now",
                        remaining
                ));
    }

    @Override
    public Mono<ResForgotPasswordOtpVerifyDTO> checkVerifiedStatus(String email) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        String verifiedKey = VERIFIED_PREFIX + normalizedEmail;

        return reactiveRedisTemplate.hasKey(verifiedKey)
                .map(hasVerified -> {
                    if (Boolean.TRUE.equals(hasVerified)) {
                        return new ResForgotPasswordOtpVerifyDTO(true, "OTP verified and still valid");
                    } else {
                        return new ResForgotPasswordOtpVerifyDTO(false, "OTP verification expired. Please verify OTP again.");
                    }
                });
    }
}

