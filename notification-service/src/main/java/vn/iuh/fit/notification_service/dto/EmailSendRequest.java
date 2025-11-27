package vn.iuh.fit.notification_service.dto;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import vn.iuh.fit.notification_service.model.MailAlias;
import vn.iuh.fit.notification_service.model.MailTemplateCode;

public record EmailSendRequest(
        @NotEmpty List<@Valid EmailRecipient> to,
        @NotBlank String subject,
        MailAlias senderAlias,
        MailTemplateCode template,
        Map<String, Object> variables,
        Locale locale,
        @Valid EmailRecipient replyTo,
        List<AttachmentResource> attachments) {

    public MailAlias aliasOrNull() {
        return senderAlias;
    }

    public MailTemplateCode templateOrDefault() {
        return template != null ? template : MailTemplateCode.GENERIC_NOTIFICATION;
    }

    public Locale localeOrDefault() {
        return locale != null ? locale : Locale.ENGLISH;
    }

    public Map<String, Object> variablesOrEmpty() {
        return variables != null ? variables : Map.of();
    }

    public List<AttachmentResource> attachmentsOrEmpty() {
        return attachments != null ? attachments : List.of();
    }
}
