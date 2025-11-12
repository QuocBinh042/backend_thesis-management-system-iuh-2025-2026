package vn.iuh.fit.notification_service.config;

import java.util.EnumMap;
import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import vn.iuh.fit.notification_service.model.MailAlias;

@Validated
@ConfigurationProperties(prefix = "notification.mail")
public class NotificationMailProperties {

    @NotBlank
    private String brandName = "IPE IUH";

    private String brandUrl = "https://ipe-iuh.com";

    private String supportUrl = "https://ipe-iuh.com/support";

    @NotNull
    private MailAlias defaultAlias = MailAlias.ADMIN;

    @Valid
    private Map<MailAlias, AliasProperties> aliases = new EnumMap<>(MailAlias.class);

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getBrandUrl() {
        return brandUrl;
    }

    public void setBrandUrl(String brandUrl) {
        this.brandUrl = brandUrl;
    }

    public String getSupportUrl() {
        return supportUrl;
    }

    public void setSupportUrl(String supportUrl) {
        this.supportUrl = supportUrl;
    }

    public MailAlias getDefaultAlias() {
        return defaultAlias;
    }

    public void setDefaultAlias(MailAlias defaultAlias) {
        this.defaultAlias = defaultAlias;
    }

    public Map<MailAlias, AliasProperties> getAliases() {
        return aliases;
    }

    public void setAliases(Map<MailAlias, AliasProperties> aliases) {
        this.aliases = aliases;
    }

    public AliasProperties resolveAlias(MailAlias requestedAlias) {
        MailAlias effectiveAlias = requestedAlias != null ? requestedAlias : this.defaultAlias;
        AliasProperties aliasProperties = aliases.get(effectiveAlias);
        if (aliasProperties == null) {
            throw new IllegalArgumentException("Mail alias %s is not configured".formatted(effectiveAlias));
        }
        return aliasProperties;
    }

    public String brandUrlOrDefault() {
        return brandUrl != null ? brandUrl : "";
    }

    public String supportUrlOrDefault() {
        return supportUrl != null ? supportUrl : "";
    }

    public record AliasProperties(
        @NotBlank @Email String address,
        @NotBlank String personal
    ) { }
}
