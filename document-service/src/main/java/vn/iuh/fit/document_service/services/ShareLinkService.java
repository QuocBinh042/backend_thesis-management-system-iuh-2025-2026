package vn.iuh.fit.document_service.services;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.iuh.fit.document_service.configurations.ShareLinkProperties;
import vn.iuh.fit.document_service.entity.Permission;
import vn.iuh.fit.document_service.utils.JsonUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShareLinkService {

    private static final String HMAC_ALGO = "HmacSHA256";

    private final ShareLinkProperties properties;

    public String issueToken(Permission permission) {
        if (!StringUtils.hasText(properties.getJwtSecret())) {
            throw new IllegalStateException("Missing document-service.sharing.jwt-secret configuration");
        }
        if (!StringUtils.hasText(permission.getShareTokenId())) {
            throw new IllegalStateException("Share token id is not set for permission " + permission.getId());
        }

        Instant now = Instant.now();
        Instant expiresAt = permission.getExpiredAt() != null ? permission.getExpiredAt()
                : now.plusSeconds(Math.max(60, properties.getDefaultTtlSeconds()));

        String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payloadJson = String.format(
                "{\"sub\":\"%s\",\"pid\":\"%s\",\"sid\":\"%s\",\"typ\":\"%s\",\"exp\":%d,\"iat\":%d}",
                permission.getEntityId(),
                permission.getId(),
                permission.getShareTokenId(),
                permission.getEntityType().name(),
                expiresAt.getEpochSecond(),
                now.getEpochSecond());

        String header = base64Url(headerJson.getBytes(StandardCharsets.UTF_8));
        String payload = base64Url(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signature = sign(header + "." + payload, properties.getJwtSecret());

        return header + "." + payload + "." + signature;
    }

    public String buildShareUrl(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        String base = properties.getShareBaseUrl();
        if (!StringUtils.hasText(base)) {
            return token;
        }
        if (base.endsWith("/")) {
            return base + token;
        }
        return base + "/" + token;
    }

    public ShareLinkClaims parseToken(String token) {
        if (!StringUtils.hasText(properties.getJwtSecret())) {
            throw new IllegalStateException("Missing document-service.sharing.jwt-secret configuration");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid token format");
        }
        String unsigned = parts[0] + "." + parts[1];
        String expectedSignature = sign(unsigned, properties.getJwtSecret());
        if (!constantTimeEquals(expectedSignature, parts[2])) {
            throw new IllegalArgumentException("Invalid token signature");
        }
        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        Map<String, Object> payload = JsonUtils.readJson(payloadJson);
        Instant now = Instant.now();
        long exp = ((Number) payload.get("exp")).longValue();
        if (now.getEpochSecond() > exp) {
            throw new IllegalStateException("Token expired");
        }
        return new ShareLinkClaims(
                UUID.fromString((String) payload.get("pid")),
                UUID.fromString((String) payload.get("sub")),
                (String) payload.get("sid"),
                (String) payload.get("typ"),
                Instant.ofEpochSecond(((Number) payload.get("iat")).longValue()),
                Instant.ofEpochSecond(exp));
    }

    private String sign(String data, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGO));
            return base64Url(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to sign share token", ex);
        }
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }

    private String base64Url(byte[] input) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(input);
    }

    public record ShareLinkClaims(UUID permissionId, UUID entityId, String shareTokenId, String entityType,
            Instant issuedAt, Instant expiresAt) {
    }
}

