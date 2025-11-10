package vn.iuh.fit.document_service.configurations;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "document-service.sharing")
public class ShareLinkProperties {

    /**
     * Secret key used to sign share-link JWTs (HMAC SHA-256).
     */
    private String jwtSecret;

    /**
     * Default expiration (seconds) applied when no explicit expiry is provided.
     */
    private long defaultTtlSeconds = 60L * 60L * 24L * 7L; // 7 days

    /**
     * Base URL used to compose share links that FE can copy.
     */
    private String shareBaseUrl;

    public String getJwtSecret() {
        return jwtSecret;
    }

    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public long getDefaultTtlSeconds() {
        return defaultTtlSeconds;
    }

    public void setDefaultTtlSeconds(long defaultTtlSeconds) {
        this.defaultTtlSeconds = defaultTtlSeconds;
    }

    public String getShareBaseUrl() {
        return shareBaseUrl;
    }

    public void setShareBaseUrl(String shareBaseUrl) {
        this.shareBaseUrl = shareBaseUrl;
    }
}

