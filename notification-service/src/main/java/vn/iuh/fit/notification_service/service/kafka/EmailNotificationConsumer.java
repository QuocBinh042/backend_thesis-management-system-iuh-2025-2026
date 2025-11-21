package vn.iuh.fit.notification_service.service.kafka;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import vn.iuh.fit.notification_service.config.NotificationMailProperties;
import vn.iuh.fit.notification_service.dto.EmailRecipient;
import vn.iuh.fit.notification_service.dto.EmailSendRequest;
import vn.iuh.fit.notification_service.model.MailAlias;
import vn.iuh.fit.notification_service.model.MailTemplateCode;
import vn.iuh.fit.notification_service.service.MailNotificationService;
import vn.iuh.kafka.dto.EmailNotificationMessage;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationConsumer {

    private final MailNotificationService mailNotificationService;
    private final JavaMailSender mailSender;
    private final NotificationMailProperties mailProperties;

    @KafkaListener(
        topics = "email.notification",
        groupId = "notification-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleEmailNotification(
            @Payload EmailNotificationMessage message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment) {
        
        try {
            log.info("Received email notification from Kafka - topic: {}, partition: {}, offset: {}, to: {}", 
                topic, partition, offset, message.getTo());

            MailAlias alias = message.getSenderAlias() != null 
                ? MailAlias.valueOf(message.getSenderAlias()) 
                : MailAlias.NOREPLY;

            NotificationMailProperties.AliasProperties aliasProperties = mailProperties.resolveAlias(alias);

            if (!message.getIsHtml() && message.getBody() != null) {
                sendPlainTextEmail(message.getTo(), message.getSubject(), message.getBody(), aliasProperties);
            } else {
                EmailSendRequest emailRequest = new EmailSendRequest(
                    java.util.List.of(new EmailRecipient(message.getTo(), null)),
                    message.getSubject(),
                    alias,
                    message.getIsHtml() ? MailTemplateCode.GENERIC_NOTIFICATION : null,
                    message.getVariables(),
                    Locale.forLanguageTag("vi"),
                    null
                );
                mailNotificationService.sendEmail(emailRequest);
            }

            log.info("Email sent successfully via Kafka - to: {}", message.getTo());

            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        } catch (Exception e) {
            log.error("Failed to process email notification from Kafka - to: {}", message.getTo(), e);
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
        }
    }

    private void sendPlainTextEmail(String to, String subject, String body, 
                                    NotificationMailProperties.AliasProperties aliasProperties) 
            throws MessagingException, UnsupportedEncodingException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(
            mimeMessage,
            false,
            StandardCharsets.UTF_8.name()
        );

        helper.setSubject(subject);
        helper.setText(body, false);
        helper.setSentDate(Date.from(Instant.now()));
        helper.setFrom(aliasProperties.address(), aliasProperties.personal());
        helper.setTo(new InternetAddress(to));

        mailSender.send(mimeMessage);
        log.info("Plain text email sent to: {}", to);
    }
}

