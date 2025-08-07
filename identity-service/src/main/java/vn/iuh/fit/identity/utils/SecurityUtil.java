package vn.iuh.fit.identity.utils;

import com.nimbusds.jose.util.Base64;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.User;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @author IUH Software Development Team
 * @version 1.0
 * @file SecurityUtil.java
 * @date 6/4/2025 1:41 AM
 * @project Thesis Management System
 * @copyright Copyright (c) 2025 Industrial University of Ho Chi Minh City (IUH). All rights reserved.
 * @since 1.0
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class SecurityUtil {
    public static final MacAlgorithm JWT_ALGORITHM = MacAlgorithm.HS512;
    @Value("${spring.security.authentication.jwt.base64-secret}")
    private String jwtSecret;
    @Value("${spring.security.authentication.jwt.access-token-validity-in-seconds}")
    private Long accessTokenExpiration;
    @Value("${spring.security.authentication.jwt.refresh-token-validity-in-seconds}")
    private Long refreshTokenExpiration;

    private final ReactiveRedisTemplate<String, String> redisTemplate;


    private final JwtEncoder jwtEncoder;

    public String createAccessToken(User user, Set<String> roles, List<String> permissions) {
        Instant now = Instant.now();
        Instant validity = now.plus(accessTokenExpiration, ChronoUnit.SECONDS);
        String scope = buildScope(permissions);

        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()
                .issuer("IUH-Development-Team")
                .subject(user.getId())
                .issuedAt(now)
                .id(UUID.randomUUID().toString())
                .expiresAt(validity);
//                .claim("roles", roles)
//                .claim("scope", scope);

//        if (user.getFacultyId() != null) {
//            claimsBuilder.claim("facultyId", user.getFacultyId());
//        }

        JwtClaimsSet claims = claimsBuilder.build();
        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }


    public String createRefreshToken(User user, Set<String> roles, List<String> permissions) {
        Instant now = Instant.now();
        Instant validity = now.plus(refreshTokenExpiration, ChronoUnit.SECONDS);
        String scope = buildScope(permissions);

        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()
                .issuer("IUH-Development-Team")
                .subject(user.getId())
                .issuedAt(now)
                .id(UUID.randomUUID().toString())
                .expiresAt(validity);
//                .claim("roles", roles)
//                .claim("scope", scope);
//
//        if (user.getFacultyId() != null) {
//            claimsBuilder.claim("facultyId", user.getFacultyId());
//        }

        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();
        JwtClaimsSet claims = claimsBuilder.build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }


    private SecretKey getSecretKey() {
        byte[] keyBytes = Base64.from(jwtSecret).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length,
                JWT_ALGORITHM.getName());
    }

//    public Mono<Jwt> checkToken(String token) {
//        JwtDecoder jwtDecoder = NimbusJwtDecoder
//                .withSecretKey(getSecretKey())
//                .macAlgorithm(JWT_ALGORITHM)
//                .build();
//
//        try {
//            Jwt jwt = jwtDecoder.decode(token);
//            String jti = jwt.getId();
//            String sub = jwt.getSubject();
//
//            String key = "logout_blacklist_" + sub + "_" + jti;
//            log.info("Checking blacklist with key: {}", key);
//
//            return redisTemplate.hasKey(key)
//                    .flatMap(isBlacklisted -> {
//                        if (Boolean.TRUE.equals(isBlacklisted)) {
//                            return Mono.error(new RuntimeException("Token is blacklisted"));
//                        }
//                        return Mono.just(jwt);
//                    });
//
//        } catch (Exception e) {
//            log.error("Error decoding JWT token: {}", e.getMessage());
//            return Mono.error(new RuntimeException("Invalid JWT token", e));
//        }
//    }

    public Mono<Jwt> checkToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new RuntimeException("Access token is null or empty");
        }
        JwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(
                getSecretKey()).macAlgorithm(JWT_ALGORITHM).build();
        try {
            Jwt jwt = jwtDecoder.decode(token);
            log.info("Decoded JWT: {}", jwt);
            return Mono.just(jwt);
        } catch (Exception e) {
            log.error("Error decoding JWT token: {}", e.getMessage());
            throw new RuntimeException("Invalid JWT token", e);
        }
    }


    private String buildScope(List<String> permissions) {
        return permissions == null ? "" : String.join(" ", permissions.stream()
                .map(String::toUpperCase)
                .toList());
    }
}
