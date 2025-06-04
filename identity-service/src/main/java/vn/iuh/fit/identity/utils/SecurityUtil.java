package vn.iuh.fit.identity.utils;

import com.mongodb.lang.Nullable;
import com.nimbusds.jose.util.Base64;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.jwt.*;
import reactor.core.publisher.Mono;
import vn.iuh.fit.identity.domain.User;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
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

    private final JwtEncoder jwtEncoder;

    public String createAccessToken(User user, String role, @Nullable Set<String> permissions) {
        Instant now = Instant.now();
        Instant validity = now.plus(accessTokenExpiration, ChronoUnit.SECONDS);
        String scope = buildScope(role, permissions);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("IUH-Development-Team")
                .subject(user.getUsername())
                .issuedAt(now)
                .id(UUID.randomUUID().toString())
                .expiresAt(validity)
                .claim("scope", scope)
                .build();
        JwsHeader jwsHeader = JwsHeader.with(JWT_ALGORITHM).build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
    }

    private SecretKey getSecretKey() {
        byte[] keyBytes = Base64.from(jwtSecret).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length,
                JWT_ALGORITHM.getName());
    }

    public Mono<Jwt> checkToken(String token) {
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

    private String buildScope(String roleName, @Nullable Set<String> permissions) {
        List<String> scopes = new ArrayList<>();
        if (roleName != null) {
            scopes.add(roleName.toUpperCase());
        }
        if (permissions != null && !permissions.isEmpty()) {
            scopes.addAll(permissions.stream()
                    .map(String::toUpperCase)
                    .toList());
        }
        return String.join(" ", scopes);
    }

}
