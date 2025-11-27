package vn.iuh.fit.notification_service.service;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.core.io.ByteArrayResource;

import vn.iuh.fit.notification_service.config.NotificationMailProperties;
import vn.iuh.fit.notification_service.dto.EmailRecipient;
import vn.iuh.fit.notification_service.dto.EmailSendRequest;
import vn.iuh.fit.notification_service.dto.AttachmentResource;
import vn.iuh.fit.notification_service.exception.EmailDeliveryException;
import vn.iuh.fit.notification_service.model.MailAlias;
import vn.iuh.fit.notification_service.model.MailTemplateCode;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailNotificationService {

    private final JavaMailSender mailSender;
    private final MailTemplateRenderer templateRenderer;
    private final NotificationMailProperties mailProperties;
    private final MarkdownRenderer markdownRenderer;

    public String sendEmail(EmailSendRequest request) {
        String trackingId = UUID.randomUUID().toString();
        MailAlias alias = request.aliasOrNull();
        NotificationMailProperties.AliasProperties aliasProperties = mailProperties.resolveAlias(alias);
        MailTemplateCode templateCode = request.templateOrDefault();
        Locale locale = request.localeOrDefault();

        Map<String, Object> model = buildModel(request);
        String body = templateRenderer.render(templateCode, locale, model);

        try {
            MimeMessage[] messages = buildMessagesPerRecipient(
                    request, body, aliasProperties, Date.from(Instant.now()));
            mailSender.send(messages);
            log.info("Email [{}] dispatched to {} recipients via alias {}", trackingId, request.to().size(),
                    aliasProperties.address());
            return trackingId;
        } catch (MessagingException | UnsupportedEncodingException ex) {
            throw new EmailDeliveryException("Unable to send email", ex);
        }
    }

    private MimeMessage[] buildMessagesPerRecipient(
            EmailSendRequest request,
            String body,
            NotificationMailProperties.AliasProperties aliasProperties,
            Date sentDate) throws MessagingException, UnsupportedEncodingException {
        List<EmailRecipient> recipients = request.to();
        if (CollectionUtils.isEmpty(recipients)) {
            throw new IllegalArgumentException("At least one recipient is required");
        }
        MimeMessage[] messages = new MimeMessage[recipients.size()];
        for (int i = 0; i < recipients.size(); i++) {
            var mimeMessage = mailSender.createMimeMessage();
            var helper = new MimeMessageHelper(
                    mimeMessage,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name());

            helper.setSubject(request.subject().strip());
            helper.setText(body, true);
            helper.setSentDate(sentDate);
            helper.setFrom(aliasProperties.address(), aliasProperties.personal());
            helper.setTo(buildAddress(recipients.get(i).email(), recipients.get(i).name()));

            EmailRecipient replyTo = request.replyTo();
            if (replyTo != null) {
                if (StringUtils.hasText(replyTo.name())) {
                    helper.setReplyTo(replyTo.email(), replyTo.name());
                } else {
                    helper.setReplyTo(replyTo.email());
                }
            }

            attachInlineFiles(helper, request.attachmentsOrEmpty());
            messages[i] = mimeMessage;
        }
        return messages;
    }

    private InternetAddress buildAddress(String email, String personal) {
        try {
            InternetAddress address = new InternetAddress(email);
            if (StringUtils.hasText(personal)) {
                address.setPersonal(personal, StandardCharsets.UTF_8.name());
            }
            return address;
        } catch (MessagingException | UnsupportedEncodingException ex) {
            throw new EmailDeliveryException("Invalid recipient address %s".formatted(email), ex);
        }
    }

    private Map<String, Object> buildModel(EmailSendRequest request) {
        Map<String, Object> model = new HashMap<>();
        model.put("brandName", mailProperties.getBrandName());
        model.put("brandUrl", mailProperties.brandUrlOrDefault());
        model.put("supportUrl", mailProperties.supportUrlOrDefault());
        model.put("subject", request.subject());
        model.putAll(request.variablesOrEmpty());
        convertMarkdownFields(model);
        return model;
    }

    private void convertMarkdownFields(Map<String, Object> model) {
        renderIfPresent(model, "message");
    }

    private void renderIfPresent(Map<String, Object> model, String key) {
        Object value = model.get(key);
        if (value instanceof String text && StringUtils.hasText(text)) {
            model.put(key, markdownRenderer.render(text));
        }
    }

    private void attachInlineFiles(MimeMessageHelper helper, List<AttachmentResource> attachments) {
        if (CollectionUtils.isEmpty(attachments)) {
            return;
        }
        for (AttachmentResource attachment : attachments) {
            try {
                if (attachment.getData() == null || attachment.getData().length == 0) {
                    continue;
                }
                ByteArrayResource resource = new ByteArrayResource(attachment.getData());
                helper.addAttachment(attachment.getFilename(), resource, attachment.getMimeType());
            } catch (Exception ex) {
                log.warn("Skip attachment {} due to decode error: {}", attachment.getFilename(), ex.getMessage());
            }
        }
    }
}
