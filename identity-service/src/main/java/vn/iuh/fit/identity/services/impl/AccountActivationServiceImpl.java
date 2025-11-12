package vn.iuh.fit.identity.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.User;
import vn.iuh.fit.identity.domain.response.ResActivationOtpSendDTO;
import vn.iuh.fit.identity.domain.response.ResActivationOtpVerifyDTO;
import vn.iuh.fit.identity.repositories.UserRepository;
import vn.iuh.fit.identity.services.AccountActivationService;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Locale;

/**
 * Triển khai nghiệp vụ OTP kích hoạt tài khoản lưu trữ trên Redis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountActivationServiceImpl implements AccountActivationService {

    private static final String OTP_CACHE_PREFIX = "activation:otp:";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final ReactiveRedisTemplate<String, String> redisTemplate;

    @Value("${application.activation.otp-length:6}")
    private int otpLength;

    @Value("${application.activation.ttl-seconds:300}")
    private long otpTtlSeconds;

    @Override
    public Mono<ResActivationOtpSendDTO> sendActivationOtp(String rawIdentifier) {
        ActivationIdentifier identifier = resolveIdentifier(rawIdentifier);
        String redisKey = buildRedisKey(identifier);

        return findUser(identifier)
                .flatMap(user -> {
                    if (user.isEnabled()) {
                        return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,
                                "Tài khoản đã được kích hoạt trước đó"));
                    }

                    return redisTemplate.opsForValue()
                            .get(redisKey)
                            .flatMap(existingOtp -> redisTemplate.getExpire(redisKey)
                                    .defaultIfEmpty(Duration.ofSeconds(otpTtlSeconds))
                                    .map(ttl -> ResActivationOtpSendDTO.builder()
                                            .identifier(identifier.value())
                                            .reusedExistingOtp(true)
                                            .expiresInSeconds(sanitizeTtl(ttl.getSeconds()))
                                            .message(
                                                    "OTP hiện vẫn còn hiệu lực, vui lòng kiểm tra email hoặc hộp thư rác")
                                            .build()))
                            .switchIfEmpty(Mono.defer(() -> createAndCacheOtp(user, identifier, redisKey)));
                });
    }

    @Override
    public Mono<ResActivationOtpVerifyDTO> verifyActivationOtp(String rawIdentifier, String otp) {
        ActivationIdentifier identifier = resolveIdentifier(rawIdentifier);
        String redisKey = buildRedisKey(identifier);

        return findUser(identifier)
                .flatMap(user -> {
                    if (user.isEnabled()) {
                        return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,
                                "Tài khoản đã được kích hoạt trước đó"));
                    }

                    return redisTemplate.opsForValue().get(redisKey)
                            .switchIfEmpty(Mono.error(new ResponseStatusException(
                                    HttpStatus.GONE, "OTP đã hết hạn hoặc chưa được yêu cầu")))
                            .flatMap(cachedOtp -> {
                                if (!cachedOtp.equals(otp)) {
                                    return Mono.error(new ResponseStatusException(
                                            HttpStatus.BAD_REQUEST, "OTP không chính xác"));
                                }

                                user.setEnabled(true);
                                return userRepository.save(user)
                                        .flatMap(saved -> redisTemplate.delete(redisKey)
                                                .onErrorResume(ex -> {
                                                    log.warn("Không thể xóa OTP cho {}: {}", identifier.value(),
                                                            ex.getMessage());
                                                    return Mono.just(0L);
                                                })
                                                .thenReturn(buildVerifyResponse(saved)));
                            });
                });
    }

    private Mono<ResActivationOtpSendDTO> createAndCacheOtp(User user,
            ActivationIdentifier identifier,
            String redisKey) {
        String otp = generateOtp();
        Duration ttl = Duration.ofSeconds(otpTtlSeconds);

        return redisTemplate.opsForValue()
                .set(redisKey, otp, ttl)
                .flatMap(success -> {
                    if (!Boolean.TRUE.equals(success)) {
                        return Mono.error(new ResponseStatusException(
                                HttpStatus.INTERNAL_SERVER_ERROR, "Không thể lưu OTP, vui lòng thử lại sau"));
                    }

                    return dispatchOtp(user, otp)
                            .thenReturn(ResActivationOtpSendDTO.builder()
                                    .identifier(identifier.value())
                                    .reusedExistingOtp(false)
                                    .expiresInSeconds(ttl.getSeconds())
                                    .message("OTP kích hoạt đã được gửi")
                                    .build());
                });
    }

    private Mono<User> findUser(ActivationIdentifier identifier) {
        Mono<User> userMono = switch (identifier.type()) {
            case EMAIL -> userRepository.findByEmail(identifier.value().toLowerCase(Locale.ROOT));
            case USERNAME -> userRepository.findByUsername(identifier.value());
        };

        return userMono.switchIfEmpty(Mono.error(new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản tương ứng")));
    }

    private String buildRedisKey(ActivationIdentifier identifier) {
        return OTP_CACHE_PREFIX + identifier.type().name().toLowerCase(Locale.ROOT) + ":" + identifier.value();
    }

    private ActivationIdentifier resolveIdentifier(String rawIdentifier) {
        if (rawIdentifier == null || rawIdentifier.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "identifier không hợp lệ");
        }
        String trimmed = rawIdentifier.trim();
        if (trimmed.contains("@")) {
            return new ActivationIdentifier(trimmed.toLowerCase(Locale.ROOT), IdentifierType.EMAIL);
        }
        return new ActivationIdentifier(trimmed, IdentifierType.USERNAME);
    }

    private long sanitizeTtl(long ttlSeconds) {
        long sanitized = ttlSeconds <= 0 ? otpTtlSeconds : ttlSeconds;
        return Math.min(sanitized, otpTtlSeconds);
    }

    private String generateOtp() {
        int length = Math.max(4, otpLength);
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(SECURE_RANDOM.nextInt(10));
        }
        return builder.toString();
    }

    private Mono<Void> dispatchOtp(User user, String otp) {
        // TODO: Tích hợp notification-service để gửi OTP (email/SMS). Tạm thời ghi log
        // ở mức debug.
        log.debug("Generated activation OTP for user {} - OTP hidden for security", user.getUsername());
        return Mono.empty();
    }

    private ResActivationOtpVerifyDTO buildVerifyResponse(User user) {
        return ResActivationOtpVerifyDTO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .enabled(true)
                .message("Tài khoản đã được kích hoạt thành công")
                .build();
    }

    private record ActivationIdentifier(String value, IdentifierType type) {
    }

    private enum IdentifierType {
        USERNAME,
        EMAIL
    }
}
